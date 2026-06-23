package com.enterprise.agent.orchestrator.mq;

import com.enterprise.agent.orchestrator.engine.WorkflowEngine;
import com.enterprise.agent.orchestrator.engine.WorkflowExecutionRecorder;
import com.enterprise.agent.orchestrator.workflow.model.WorkflowExecutionResult;
import com.enterprise.agent.orchestrator.workflow.parser.WorkflowDagParser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * 工作流异步执行消费者。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "agent.orchestrator.mq", name = "enabled", havingValue = "true")
public class WorkflowExecutionConsumer {

    private final WorkflowDagParser dagParser;
    private final WorkflowEngine workflowEngine;
    private final WorkflowExecutionRecorder executionRecorder;

    @RabbitListener(queues = "${agent.orchestrator.mq.execution-queue}")
    public void onExecutionMessage(WorkflowExecutionMessage message) {
        log.info("Consuming workflow execution: {}", message.getExecutionId());
        try {
            WorkflowExecutionResult result = workflowEngine.executeWithId(
                    dagParser.parse(message.getDagJson()),
                    message.getWorkflowCode(),
                    message.getExecutionId(),
                    message.getInput(),
                    message.getUserId());
            if ("COMPLETED".equals(result.getStatus())) {
                executionRecorder.markCompleted(message.getExecutionId(), result);
            } else {
                executionRecorder.markFailed(message.getExecutionId(), result.getErrorMessage(), result.getContext());
            }
        } catch (Exception ex) {
            log.error("Async workflow execution failed: {}", message.getExecutionId(), ex);
            executionRecorder.markFailed(message.getExecutionId(), ex.getMessage(), null);
        }
    }
}
