package com.enterprise.agent.llm.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * LLM 模块自动配置。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Configuration
@ComponentScan(basePackages = "com.enterprise.agent.llm")
@EnableConfigurationProperties(LlmProperties.class)
public class LlmAutoConfiguration {
}
