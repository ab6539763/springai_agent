package com.enterprise.agent.orchestrator.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 编排引擎配置。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Data
@Component
@ConfigurationProperties(prefix = "agent.orchestrator")
public class OrchestratorProperties {

    private boolean enabled = true;

    private Mq mq = new Mq();

    @Data
    public static class Mq {

        private boolean enabled = false;

        private String exchange = "agent.workflow";

        private String executionQueue = "agent.workflow.executions";

        private String executionRoutingKey = "workflow.execution";
    }
}
