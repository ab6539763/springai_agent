package com.enterprise.agent.llm;

/**
 * LLM 模块标识类，用于 Maven 编译期模块边界校验。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
public final class LlmModule {

    public static final String MODULE_NAME = "agent-llm";

    private LlmModule() {
        throw new UnsupportedOperationException("Utility class");
    }
}
