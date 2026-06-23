package com.enterprise.agent.orchestrator.mq;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * MQ 未启用时的空实现。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Component
@ConditionalOnProperty(prefix = "agent.orchestrator.mq", name = "enabled", havingValue = "false", matchIfMissing = true)
public class NoOpWorkflowMessagePublisher implements WorkflowMessagePublisher {

    @Override
    public void publishExecution(WorkflowExecutionMessage message) {
        // no-op
    }
}
