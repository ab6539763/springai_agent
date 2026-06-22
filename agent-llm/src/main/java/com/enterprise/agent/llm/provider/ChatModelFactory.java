package com.enterprise.agent.llm.provider;

import com.enterprise.agent.llm.model.LlmModelConfig;
import com.enterprise.agent.llm.model.LlmProviderType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.ai.ollama.api.OllamaOptions;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * 按提供商类型创建 {@link ChatModel} 实例。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Slf4j
@Component
public class ChatModelFactory {

    public ChatModel create(LlmModelConfig config) {
        return switch (config.getProvider()) {
            case MOCK -> new MockChatModel(config.getModelName());
            case OPENAI -> createOpenAiCompatible(config, config.getBaseUrl());
            case AZURE_OPENAI -> createAzureOpenAi(config);
            case QWEN -> createOpenAiCompatible(config,
                    StringUtils.hasText(config.getBaseUrl())
                            ? config.getBaseUrl()
                            : "https://dashscope.aliyuncs.com/compatible-mode");
            case DEEPSEEK -> createOpenAiCompatible(config,
                    StringUtils.hasText(config.getBaseUrl())
                            ? config.getBaseUrl()
                            : "https://api.deepseek.com");
            case OLLAMA -> createOllama(config);
        };
    }

    private ChatModel createOpenAiCompatible(LlmModelConfig config, String baseUrl) {
        OpenAiApi.Builder apiBuilder = OpenAiApi.builder()
                .baseUrl(baseUrl)
                .apiKey(StringUtils.hasText(config.getApiKey()) ? config.getApiKey() : "sk-placeholder");
        OpenAiApi api = apiBuilder.build();
        OpenAiChatOptions options = OpenAiChatOptions.builder()
                .model(config.getModelName())
                .temperature(config.getTemperature())
                .maxTokens(config.getMaxTokens())
                .build();
        return OpenAiChatModel.builder()
                .openAiApi(api)
                .defaultOptions(options)
                .toolCallingManager(ToolCallingManager.builder().build())
                .build();
    }

    private ChatModel createAzureOpenAi(LlmModelConfig config) {
        String endpoint = StringUtils.hasText(config.getBaseUrl()) ? config.getBaseUrl() : "";
        OpenAiApi api = OpenAiApi.builder()
                .baseUrl(endpoint)
                .apiKey(StringUtils.hasText(config.getApiKey()) ? config.getApiKey() : "azure-key")
                .build();
        OpenAiChatOptions options = OpenAiChatOptions.builder()
                .model(config.getModelName())
                .temperature(config.getTemperature())
                .maxTokens(config.getMaxTokens())
                .build();
        return OpenAiChatModel.builder()
                .openAiApi(api)
                .defaultOptions(options)
                .toolCallingManager(ToolCallingManager.builder().build())
                .build();
    }

    private ChatModel createOllama(LlmModelConfig config) {
        String baseUrl = StringUtils.hasText(config.getBaseUrl()) ? config.getBaseUrl() : "http://localhost:11434";
        OllamaApi api = OllamaApi.builder().baseUrl(baseUrl).build();
        OllamaOptions options = OllamaOptions.builder()
                .model(config.getModelName())
                .temperature(config.getTemperature())
                .build();
        return OllamaChatModel.builder()
                .ollamaApi(api)
                .defaultOptions(options)
                .toolCallingManager(ToolCallingManager.builder().build())
                .build();
    }
}
