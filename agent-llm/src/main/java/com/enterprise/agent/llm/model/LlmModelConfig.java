package com.enterprise.agent.llm.model;

import lombok.Data;

import java.util.HashMap;
import java.util.Map;

/**
 * 单个 LLM 模型配置（可从 Nacos 动态加载）。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Data
public class LlmModelConfig {

    /** 模型唯一编码 */
    private String modelCode;

    /** 展示名称 */
    private String displayName;

    /** 提供商类型 */
    private LlmProviderType provider = LlmProviderType.MOCK;

    /** API 端点 */
    private String baseUrl;

    /** API 密钥 */
    private String apiKey;

    /** 模型名称（提供商侧） */
    private String modelName;

    /** 默认温度 */
    private Double temperature = 0.7;

    /** 最大输出 Token */
    private Integer maxTokens = 4096;

    /** 是否启用 */
    private boolean enabled = true;

    /** 扩展参数 */
    private Map<String, Object> extra = new HashMap<>();
}
