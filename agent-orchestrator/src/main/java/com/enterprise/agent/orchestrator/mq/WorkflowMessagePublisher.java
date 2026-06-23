package com.enterprise.agent.orchestrator.mq;

/**
 * 工作流消息发布器。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
public interface WorkflowMessagePublisher {

    void publishExecution(WorkflowExecutionMessage message);
}
