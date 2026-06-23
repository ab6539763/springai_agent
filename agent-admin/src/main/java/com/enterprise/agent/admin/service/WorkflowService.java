package com.enterprise.agent.admin.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.enterprise.agent.admin.dto.workflow.WorkflowCreateRequest;
import com.enterprise.agent.admin.dto.workflow.WorkflowExecuteRequest;
import com.enterprise.agent.admin.dto.workflow.WorkflowExecutionResponse;
import com.enterprise.agent.admin.dto.workflow.WorkflowResponse;
import com.enterprise.agent.admin.entity.WorkflowDefinition;
import com.enterprise.agent.admin.entity.WorkflowExecution;
import com.enterprise.agent.admin.mapper.WorkflowDefinitionMapper;
import com.enterprise.agent.admin.mapper.WorkflowExecutionMapper;
import com.enterprise.agent.common.enums.ErrorCode;
import com.enterprise.agent.common.exception.BizException;
import com.enterprise.agent.orchestrator.config.OrchestratorProperties;
import com.enterprise.agent.orchestrator.engine.WorkflowEngine;
import com.enterprise.agent.orchestrator.engine.WorkflowExecutionRecorder;
import com.enterprise.agent.orchestrator.mq.WorkflowExecutionMessage;
import com.enterprise.agent.orchestrator.mq.WorkflowMessagePublisher;
import com.enterprise.agent.orchestrator.workflow.model.WorkflowDag;
import com.enterprise.agent.orchestrator.workflow.model.WorkflowExecutionResult;
import com.enterprise.agent.orchestrator.workflow.parser.WorkflowDagParser;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 工作流定义与执行服务。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WorkflowService {

    private final WorkflowDefinitionMapper definitionMapper;
    private final WorkflowExecutionMapper executionMapper;
    private final WorkflowDagParser dagParser;
    private final WorkflowEngine workflowEngine;
    private final WorkflowExecutionRecorder executionRecorder;
    private final WorkflowMessagePublisher messagePublisher;
    private final OrchestratorProperties orchestratorProperties;
    private final ObjectMapper objectMapper;

    private final ExecutorService asyncExecutor = Executors.newVirtualThreadPerTaskExecutor();

    @Transactional
    public WorkflowResponse create(WorkflowCreateRequest request, Long userId) {
        Long exists = definitionMapper.selectCount(new LambdaQueryWrapper<WorkflowDefinition>()
                .eq(WorkflowDefinition::getWorkflowCode, request.getWorkflowCode()));
        if (exists != null && exists > 0) {
            throw new BizException(ErrorCode.WORKFLOW_CODE_EXISTS);
        }

        String dagJson = toDagJson(request.getDag());
        dagParser.parse(dagJson);

        WorkflowDefinition definition = new WorkflowDefinition();
        definition.setWorkflowCode(request.getWorkflowCode());
        definition.setName(request.getName());
        definition.setDescription(request.getDescription());
        definition.setDagDefinition(dagJson);
        definition.setStatus("ACTIVE");
        definition.setVersion(1);
        definition.setCreatedBy(userId);
        definitionMapper.insert(definition);
        return toResponse(definition);
    }

    public List<WorkflowResponse> listAll() {
        return definitionMapper.selectList(new LambdaQueryWrapper<WorkflowDefinition>()
                        .orderByDesc(WorkflowDefinition::getCreatedAt))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public WorkflowResponse getById(Long id) {
        return toResponse(getRequiredDefinition(id));
    }

    @Transactional
    public WorkflowExecutionResponse execute(Long workflowId, WorkflowExecuteRequest request, Long userId) {
        WorkflowDefinition definition = getRequiredDefinition(workflowId);
        WorkflowDag dag = dagParser.parse(definition.getDagDefinition());
        String executionId = UUID.randomUUID().toString().replace("-", "");

        WorkflowExecution execution = new WorkflowExecution();
        execution.setWorkflowId(workflowId);
        execution.setExecutionId(executionId);
        execution.setStatus("RUNNING");
        execution.setContext(writeJson(request.getInput() == null ? Map.of() : Map.of("input", request.getInput())));
        execution.setStartedAt(LocalDateTime.now());
        execution.setCreatedAt(LocalDateTime.now());
        executionMapper.insert(execution);

        if (request.isAsync()) {
            dispatchAsync(definition, dag, executionId, request.getInput(), userId);
            return toExecutionResponse(execution, definition.getWorkflowCode(), null);
        }

        WorkflowExecutionResult result = workflowEngine.executeWithId(
                dag, definition.getWorkflowCode(), executionId, request.getInput(), userId);
        persistSyncResult(execution, result);
        return toExecutionResponse(executionMapper.selectById(execution.getId()), definition.getWorkflowCode(), result);
    }

    public WorkflowExecutionResponse getExecution(String executionId) {
        WorkflowExecution execution = executionMapper.selectOne(new LambdaQueryWrapper<WorkflowExecution>()
                .eq(WorkflowExecution::getExecutionId, executionId));
        if (execution == null) {
            throw new BizException(ErrorCode.WORKFLOW_EXECUTION_NOT_FOUND);
        }
        WorkflowDefinition definition = definitionMapper.selectById(execution.getWorkflowId());
        String workflowCode = definition == null ? null : definition.getWorkflowCode();
        return toExecutionResponse(execution, workflowCode, null);
    }

    public List<WorkflowExecutionResponse> listExecutions(Long workflowId) {
        getRequiredDefinition(workflowId);
        return executionMapper.selectList(new LambdaQueryWrapper<WorkflowExecution>()
                        .eq(WorkflowExecution::getWorkflowId, workflowId)
                        .orderByDesc(WorkflowExecution::getStartedAt))
                .stream()
                .map(execution -> toExecutionResponse(execution, null, null))
                .toList();
    }

    private void dispatchAsync(WorkflowDefinition definition,
                               WorkflowDag dag,
                               String executionId,
                               Map<String, Object> input,
                               Long userId) {
        if (orchestratorProperties.getMq().isEnabled()) {
            messagePublisher.publishExecution(WorkflowExecutionMessage.builder()
                    .executionId(executionId)
                    .workflowId(definition.getId())
                    .workflowCode(definition.getWorkflowCode())
                    .dagJson(definition.getDagDefinition())
                    .input(input)
                    .userId(userId)
                    .build());
            return;
        }

        CompletableFuture.runAsync(() -> {
            WorkflowExecutionResult result = workflowEngine.executeWithId(
                    dag, definition.getWorkflowCode(), executionId, input, userId);
            if ("COMPLETED".equals(result.getStatus())) {
                executionRecorder.markCompleted(executionId, result);
            } else {
                executionRecorder.markFailed(executionId, result.getErrorMessage(), result.getContext());
            }
        }, asyncExecutor);
    }

    private void persistSyncResult(WorkflowExecution execution, WorkflowExecutionResult result) {
        execution.setStatus(result.getStatus());
        execution.setContext(writeJson(result.getContext()));
        execution.setResult(writeJson(Map.of(
                "finalOutput", result.getFinalOutput(),
                "durationMs", result.getDurationMs(),
                "steps", result.getSteps())));
        execution.setErrorMessage(result.getErrorMessage());
        execution.setFinishedAt(LocalDateTime.now());
        executionMapper.updateById(execution);
    }

    private WorkflowDefinition getRequiredDefinition(Long id) {
        WorkflowDefinition definition = definitionMapper.selectById(id);
        if (definition == null) {
            throw new BizException(ErrorCode.WORKFLOW_NOT_FOUND);
        }
        return definition;
    }

    private String toDagJson(Map<String, Object> dag) {
        try {
            return objectMapper.writeValueAsString(dag);
        } catch (Exception ex) {
            throw new BizException(ErrorCode.WORKFLOW_DAG_INVALID, ex.getMessage());
        }
    }

    private WorkflowResponse toResponse(WorkflowDefinition definition) {
        return WorkflowResponse.builder()
                .id(definition.getId())
                .workflowCode(definition.getWorkflowCode())
                .name(definition.getName())
                .description(definition.getDescription())
                .dag(readJson(definition.getDagDefinition()))
                .status(definition.getStatus())
                .version(definition.getVersion())
                .createdAt(definition.getCreatedAt())
                .updatedAt(definition.getUpdatedAt())
                .build();
    }

    private WorkflowExecutionResponse toExecutionResponse(WorkflowExecution execution,
                                                          String workflowCode,
                                                          WorkflowExecutionResult inlineResult) {
        String finalOutput = null;
        if (inlineResult != null) {
            finalOutput = inlineResult.getFinalOutput();
        } else if (execution.getResult() != null) {
            Map<String, Object> resultMap = readJsonMap(execution.getResult());
            if (resultMap != null && resultMap.get("finalOutput") != null) {
                finalOutput = resultMap.get("finalOutput").toString();
            }
        }
        return WorkflowExecutionResponse.builder()
                .executionId(execution.getExecutionId())
                .workflowId(execution.getWorkflowId())
                .workflowCode(workflowCode)
                .status(execution.getStatus())
                .finalOutput(finalOutput)
                .context(readJson(execution.getContext()))
                .result(readJson(execution.getResult()))
                .errorMessage(execution.getErrorMessage())
                .startedAt(execution.getStartedAt())
                .finishedAt(execution.getFinishedAt())
                .build();
    }

    private Object readJson(String json) {
        if (json == null) {
            return null;
        }
        try {
            return objectMapper.readValue(json, Object.class);
        } catch (Exception ex) {
            return json;
        }
    }

    private Map<String, Object> readJsonMap(String json) {
        if (json == null) {
            return null;
        }
        try {
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (Exception ex) {
            return null;
        }
    }

    private String writeJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception ex) {
            throw new BizException(ErrorCode.INTERNAL_ERROR, ex.getMessage());
        }
    }
}
