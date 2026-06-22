package com.enterprise.agent.core.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * Agent 核心模块自动配置。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Configuration
@ComponentScan(basePackages = "com.enterprise.agent.core")
@EnableConfigurationProperties(AgentsProperties.class)
public class CoreAutoConfiguration {
}
