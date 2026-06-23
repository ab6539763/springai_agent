package com.enterprise.agent.llm.router;

import com.enterprise.agent.common.enums.ErrorCode;
import com.enterprise.agent.common.exception.BizException;
import com.enterprise.agent.llm.config.LlmProperties;
import com.enterprise.agent.llm.model.LlmModelConfig;
import com.enterprise.agent.llm.provider.ChatModelFactory;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * LLM 模型注册表，支持 Nacos 配置热刷新。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Slf4j
@Component
@RefreshScope
@RequiredArgsConstructor
public class LlmModelRegistry {

    private final LlmProperties llmProperties;
    private final ChatModelFactory chatModelFactory;

    private final Map<String, ChatModel> chatModels = new ConcurrentHashMap<>();
    private final Map<String, LlmModelConfig> modelConfigs = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        refresh();
    }

    public void refresh() {
        chatModels.clear();
        modelConfigs.clear();
        llmProperties.getModels().forEach((code, config) -> {
            config.setModelCode(code);
            if (!config.isEnabled()) {
                log.info("Skip disabled LLM model: {}", code);
                return;
            }
            try {
                ChatModel chatModel = chatModelFactory.create(config);
                chatModels.put(code, chatModel);
                modelConfigs.put(code, config);
                log.info("Registered LLM model: code={}, provider={}", code, config.getProvider());
            } catch (Exception ex) {
                log.error("Failed to register LLM model: {}", code, ex);
            }
        });
    }

    public ChatModel getChatModel(String modelCode) {
        ChatModel chatModel = chatModels.get(modelCode);
        if (chatModel == null) {
            throw new BizException(ErrorCode.LLM_MODEL_NOT_FOUND, "模型不存在或未启用: " + modelCode);
        }
        return chatModel;
    }

    public ChatModel getDefaultChatModel() {
        return getChatModel(llmProperties.getDefaultModel());
    }

    public LlmModelConfig getModelConfig(String modelCode) {
        LlmModelConfig config = modelConfigs.get(modelCode);
        if (config == null) {
            throw new BizException(ErrorCode.LLM_MODEL_NOT_FOUND, "模型配置不存在: " + modelCode);
        }
        return config;
    }

    public Map<String, LlmModelConfig> listModelConfigs() {
        return Map.copyOf(modelConfigs);
    }

    public String getDefaultModelCode() {
        return llmProperties.getDefaultModel();
    }
}
