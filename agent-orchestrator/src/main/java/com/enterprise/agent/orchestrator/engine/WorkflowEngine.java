package com.enterprise.agent.orchestrator.engine;

import com.enterprise.agent.common.enums.ErrorCode;
import com.enterprise.agent.common.exception.BizException;
import com.enterprise.agent.core.service.AgentExecutionResult;
import com.enterprise.agent.orchestrator.workflow.evaluator.ConditionEvaluator;
import com.enterprise.agent.orchestrator.workflow.model.StepResult;
import com.enterprise.agent.orchestrator.workflow.model.WorkflowContext;
import com.enterprise.agent.orchestrator.workflow.model.WorkflowDag;
import com.enterprise.agent.orchestrator.workflow.model.WorkflowExecutionResult;
import com.enterprise.agent.orchestrator.workflow.model.WorkflowNode;
import com.enterprise.agent.orchestrator.workflow.model.WorkflowNodeType;
import com.enterprise.agent.orchestrator.workflow.template.MessageTemplateResolver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 工作流执行引擎：支持串行、并行、条件分支。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class WorkflowEngine {

    private final WorkflowAgentExecutor agentExecutor;
    private final MessageTemplateResolver templateResolver;
    private final ConditionEvaluator conditionEvaluator;

    private final ExecutorService parallelExecutor = Executors.newVirtualThreadPerTaskExecutor();

    public WorkflowExecutionResult execute(WorkflowDag dag,
                                           String workflowCode,
                                           Map<String, Object> input,
                                           Long userId) {
        String executionId = UUID.randomUUID().toString().replace("-", "");
        return executeInternal(dag, workflowCode, executionId, input, userId);
    }

    public WorkflowExecutionResult executeWithId(WorkflowDag dag,
                                                 String workflowCode,
                                                 String executionId,
                                                 Map<String, Object> input,
                                                 Long userId) {
        return executeInternal(dag, workflowCode, executionId, input, userId);
    }

    private WorkflowExecutionResult executeInternal(WorkflowDag dag,
                                                    String workflowCode,
                                                    String executionId,
                                                    Map<String, Object> input,
                                                    Long userId) {
        Instant start = Instant.now();
        WorkflowContext context = new WorkflowContext();
        if (input != null) {
            context.getInput().putAll(input);
        }

        try {
            String currentNodeId = dag.getEntry();
            int guard = 0;
            int maxSteps = Math.max(dag.getNodes().size() * 4, 20);

            while (StringUtils.hasText(currentNodeId) && guard++ < maxSteps) {
                WorkflowNode node = dag.getNodes().get(currentNodeId);
                if (node == null) {
                    throw new BizException(ErrorCode.WORKFLOW_DAG_INVALID, "节点不存在: " + currentNodeId);
                }
                if (node.getType() == WorkflowNodeType.END) {
                    break;
                }
                currentNodeId = executeNode(dag, currentNodeId, node, context, userId, executionId);
            }

            if (guard >= maxSteps) {
                throw new BizException(ErrorCode.WORKFLOW_EXECUTION_FAILED, "工作流执行超过最大步数，可能存在环");
            }

            return WorkflowExecutionResult.builder()
                    .executionId(executionId)
                    .workflowCode(workflowCode)
                    .status("COMPLETED")
                    .finalOutput(context.getFinalOutput())
                    .durationMs(Duration.between(start, Instant.now()).toMillis())
                    .steps(new ArrayList<>(context.getSteps().values()))
                    .context(context)
                    .build();
        } catch (BizException ex) {
            log.error("Workflow execution failed: {}", executionId, ex);
            return failedResult(workflowCode, executionId, start, context, ex.getMessage());
        } catch (Exception ex) {
            log.error("Workflow execution failed: {}", executionId, ex);
            return failedResult(workflowCode, executionId, start, context, ex.getMessage());
        }
    }

    private WorkflowExecutionResult failedResult(String workflowCode,
                                                 String executionId,
                                                 Instant start,
                                                 WorkflowContext context,
                                                 String errorMessage) {
        return WorkflowExecutionResult.builder()
                .executionId(executionId)
                .workflowCode(workflowCode)
                .status("FAILED")
                .durationMs(Duration.between(start, Instant.now()).toMillis())
                .steps(new ArrayList<>(context.getSteps().values()))
                .context(context)
                .errorMessage(errorMessage)
                .build();
    }

    private String executeNode(WorkflowDag dag,
                               String nodeId,
                               WorkflowNode node,
                               WorkflowContext context,
                               Long userId,
                               String executionId) {
        return switch (node.getType()) {
            case AGENT -> executeAgentNode(nodeId, node, context, userId, executionId);
            case PARALLEL -> executeParallelNode(dag, nodeId, node, context, userId, executionId);
            case CONDITION -> executeConditionNode(nodeId, node, context);
            case END -> null;
        };
    }

    private String executeAgentNode(String nodeId,
                                    WorkflowNode node,
                                    WorkflowContext context,
                                    Long userId,
                                    String executionId) {
        long stepStart = System.currentTimeMillis();
        String message = templateResolver.resolve(node.getMessageTemplate(), context);
        try {
            AgentExecutionResult result = agentExecutor.execute(
                    node.getAgentCode(), message, userId, executionId + ":" + nodeId);
            StepResult step = StepResult.builder()
                    .nodeId(nodeId)
                    .nodeType(WorkflowNodeType.AGENT.name())
                    .agentCode(node.getAgentCode())
                    .output(result.getAnswer())
                    .durationMs(System.currentTimeMillis() - stepStart)
                    .success(true)
                    .build();
            context.putStep(nodeId, step);
            return node.getNext();
        } catch (Exception ex) {
            StepResult step = StepResult.builder()
                    .nodeId(nodeId)
                    .nodeType(WorkflowNodeType.AGENT.name())
                    .agentCode(node.getAgentCode())
                    .durationMs(System.currentTimeMillis() - stepStart)
                    .success(false)
                    .errorMessage(ex.getMessage())
                    .build();
            context.putStep(nodeId, step);
            throw new BizException(ErrorCode.WORKFLOW_EXECUTION_FAILED,
                    "节点 " + nodeId + " 执行失败: " + ex.getMessage());
        }
    }

    private String executeParallelNode(WorkflowDag dag,
                                       String nodeId,
                                       WorkflowNode node,
                                       WorkflowContext context,
                                       Long userId,
                                       String executionId) {
        long stepStart = System.currentTimeMillis();
        List<String> branches = node.getBranches();

        List<CompletableFuture<StepResult>> futures = new ArrayList<>();
        for (String branchId : branches) {
            WorkflowNode branchNode = dag.getNodes().get(branchId);
            futures.add(CompletableFuture.supplyAsync(() -> {
                WorkflowContext branchContext = copyContext(context);
                executeAgentNode(branchId, branchNode, branchContext, userId, executionId);
                return branchContext.getSteps().get(branchId);
            }, parallelExecutor));
        }

        CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new)).join();
        for (CompletableFuture<StepResult> future : futures) {
            StepResult step = future.join();
            context.putStep(step.getNodeId(), step);
            if (!step.isSuccess()) {
                throw new BizException(ErrorCode.WORKFLOW_EXECUTION_FAILED,
                        "并行分支 " + step.getNodeId() + " 执行失败");
            }
        }

        context.putStep(nodeId, StepResult.builder()
                .nodeId(nodeId)
                .nodeType(WorkflowNodeType.PARALLEL.name())
                .output("completed " + branches.size() + " branches")
                .durationMs(System.currentTimeMillis() - stepStart)
                .success(true)
                .build());
        return node.getNext();
    }

    private String executeConditionNode(String nodeId, WorkflowNode node, WorkflowContext context) {
        boolean matched = conditionEvaluator.evaluate(node, context);
        context.putStep(nodeId, StepResult.builder()
                .nodeId(nodeId)
                .nodeType(WorkflowNodeType.CONDITION.name())
                .output(Boolean.toString(matched))
                .success(true)
                .build());
        return matched ? node.getTrueNext() : node.getFalseNext();
    }

    private WorkflowContext copyContext(WorkflowContext source) {
        WorkflowContext copy = new WorkflowContext();
        copy.getInput().putAll(source.getInput());
        copy.getSteps().putAll(source.getSteps());
        copy.setFinalOutput(source.getFinalOutput());
        return copy;
    }
}
