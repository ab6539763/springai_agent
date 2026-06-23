package com.enterprise.agent.orchestrator.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * 编排引擎自动配置。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Configuration
@ComponentScan(basePackages = "com.enterprise.agent.orchestrator")
@EnableConfigurationProperties(OrchestratorProperties.class)
public class OrchestratorAutoConfiguration {
}
