package com.enterprise.agent.llm.model;

/**
 * LLM 提供商类型。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
public enum LlmProviderType {

    /** 离线 Mock，用于无密钥测试 */
    MOCK,

    /** OpenAI 官方 API */
    OPENAI,

    /** Azure OpenAI */
    AZURE_OPENAI,

    /** 通义千问（OpenAI 兼容模式） */
    QWEN,

    /** DeepSeek（OpenAI 兼容模式） */
    DEEPSEEK,

    /** Ollama 本地模型 */
    OLLAMA
}
