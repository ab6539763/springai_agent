package com.enterprise.agent.orchestrator.config;

import com.enterprise.agent.orchestrator.config.OrchestratorProperties.Mq;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ 编排相关配置（仅在 MQ 启用时装配）。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Configuration
@EnableRabbit
@ConditionalOnProperty(prefix = "agent.orchestrator.mq", name = "enabled", havingValue = "true")
@ImportAutoConfiguration(RabbitAutoConfiguration.class)
public class OrchestratorRabbitMqConfig {

    @Bean
    public DirectExchange workflowExchange(OrchestratorProperties properties) {
        return new DirectExchange(properties.getMq().getExchange(), true, false);
    }

    @Bean
    public Queue workflowExecutionQueue(OrchestratorProperties properties) {
        return new Queue(properties.getMq().getExecutionQueue(), true);
    }

    @Bean
    public Binding workflowExecutionBinding(Queue workflowExecutionQueue,
                                            DirectExchange workflowExchange,
                                            OrchestratorProperties properties) {
        Mq mq = properties.getMq();
        return BindingBuilder.bind(workflowExecutionQueue)
                .to(workflowExchange)
                .with(mq.getExecutionRoutingKey());
    }

    @Bean
    public MessageConverter workflowMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
