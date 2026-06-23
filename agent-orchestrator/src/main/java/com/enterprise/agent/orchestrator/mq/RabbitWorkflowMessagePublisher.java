package com.enterprise.agent.orchestrator.mq;

import com.enterprise.agent.orchestrator.config.OrchestratorProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * RabbitMQ 工作流执行消息发布器。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "agent.orchestrator.mq", name = "enabled", havingValue = "true")
public class RabbitWorkflowMessagePublisher implements WorkflowMessagePublisher {

    private final RabbitTemplate rabbitTemplate;
    private final OrchestratorProperties properties;

    @Override
    public void publishExecution(WorkflowExecutionMessage message) {
        rabbitTemplate.convertAndSend(
                properties.getMq().getExchange(),
                properties.getMq().getExecutionRoutingKey(),
                message);
        log.info("Published workflow execution: executionId={}, workflowCode={}",
                message.getExecutionId(), message.getWorkflowCode());
    }
}
