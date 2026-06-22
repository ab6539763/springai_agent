package com.enterprise.agent.rag.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * RAG 模块自动配置。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Configuration
@ComponentScan(basePackages = "com.enterprise.agent.rag")
@EnableConfigurationProperties(RagProperties.class)
public class RagAutoConfiguration {
}
