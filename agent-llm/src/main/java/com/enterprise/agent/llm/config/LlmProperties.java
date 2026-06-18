package com.enterprise.agent.llm.config;

import com.enterprise.agent.llm.model.LlmModelConfig;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * LLM 模型配置属性，支持 Nacos 动态刷新。
 * <p>
 * Nacos DataId 建议：{@code agent-llm.yaml}，Group：{@code AGENT_PLATFORM}
 * </p>
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Data
@Component
@ConfigurationProperties(prefix = "agent.llm")
public class LlmProperties {

    /** 默认模型编码 */
    private String defaultModel = "mock-assistant";

    /** 模型配置表：modelCode -> config */
    private Map<String, LlmModelConfig> models = new LinkedHashMap<>();
}
