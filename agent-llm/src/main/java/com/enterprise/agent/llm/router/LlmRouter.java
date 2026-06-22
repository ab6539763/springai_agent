package com.enterprise.agent.llm.router;

import com.enterprise.agent.llm.model.LlmModelConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.stereotype.Service;

/**
 * LLM 路由门面，按 modelCode 热切换模型。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
public class LlmRouter {

    private final LlmModelRegistry llmModelRegistry;

    public ChatModel route(String modelCode) {
        if (modelCode == null || modelCode.isBlank()) {
            return llmModelRegistry.getDefaultChatModel();
        }
        return llmModelRegistry.getChatModel(modelCode);
    }

    public LlmModelConfig getModelConfig(String modelCode) {
        return llmModelRegistry.getModelConfig(modelCode);
    }
}
