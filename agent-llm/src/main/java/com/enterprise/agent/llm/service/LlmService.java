package com.enterprise.agent.llm.service;

import com.enterprise.agent.llm.router.LlmRouter;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.List;

/**
 * LLM 调用统一服务。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
public class LlmService {

    private final LlmRouter llmRouter;

    public ChatResponse chat(String modelCode, List<Message> messages, ChatOptions options) {
        ChatModel chatModel = llmRouter.route(modelCode);
        Prompt prompt = options == null ? new Prompt(messages) : new Prompt(messages, options);
        return chatModel.call(prompt);
    }

    public Flux<ChatResponse> stream(String modelCode, List<Message> messages, ChatOptions options) {
        ChatModel chatModel = llmRouter.route(modelCode);
        Prompt prompt = options == null ? new Prompt(messages) : new Prompt(messages, options);
        return chatModel.stream(prompt);
    }
}
