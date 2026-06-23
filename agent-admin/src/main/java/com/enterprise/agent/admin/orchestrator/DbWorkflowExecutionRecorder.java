package com.enterprise.agent.admin.orchestrator;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.enterprise.agent.admin.entity.WorkflowExecution;
import com.enterprise.agent.admin.mapper.WorkflowExecutionMapper;
import com.enterprise.agent.orchestrator.engine.WorkflowExecutionRecorder;
import com.enterprise.agent.orchestrator.workflow.model.WorkflowContext;
import com.enterprise.agent.orchestrator.workflow.model.WorkflowExecutionResult;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 工作流执行记录持久化。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DbWorkflowExecutionRecorder implements WorkflowExecutionRecorder {

    private final WorkflowExecutionMapper executionMapper;
    private final ObjectMapper objectMapper;

    @Override
    public void markCompleted(String executionId, WorkflowExecutionResult result) {
        updateExecution(executionId, "COMPLETED", result.getContext(), buildResultMap(result), null);
    }

    @Override
    public void markFailed(String executionId, String errorMessage, WorkflowContext context) {
        updateExecution(executionId, "FAILED", context, null, errorMessage);
    }

    private void updateExecution(String executionId,
                                 String status,
                                 WorkflowContext context,
                                 Map<String, Object> result,
                                 String errorMessage) {
        WorkflowExecution execution = executionMapper.selectOne(new LambdaQueryWrapper<WorkflowExecution>()
                .eq(WorkflowExecution::getExecutionId, executionId));
        if (execution == null) {
            log.warn("Workflow execution not found for update: {}", executionId);
            return;
        }
        execution.setStatus(status);
        execution.setContext(writeJson(context));
        execution.setResult(writeJson(result));
        execution.setErrorMessage(errorMessage);
        execution.setFinishedAt(LocalDateTime.now());
        executionMapper.updateById(execution);
    }

    private Map<String, Object> buildResultMap(WorkflowExecutionResult result) {
        Map<String, Object> map = new HashMap<>();
        map.put("finalOutput", result.getFinalOutput());
        map.put("durationMs", result.getDurationMs());
        map.put("steps", result.getSteps());
        return map;
    }

    private String writeJson(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception ex) {
            log.warn("Failed to serialize workflow json", ex);
            return null;
        }
    }
}
