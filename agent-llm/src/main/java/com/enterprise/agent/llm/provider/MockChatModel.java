package com.enterprise.agent.llm.provider;

import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.ToolResponseMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.tool.ToolCallingChatOptions;
import reactor.core.publisher.Flux;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Mock LLM 实现，支持离线测试与 Tool Calling 模拟。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
public class MockChatModel implements ChatModel {

    private static final Pattern CALC_PATTERN = Pattern.compile("(\\d+\\s*[+\\-*/]\\s*\\d+)");

    private final String modelName;

    public MockChatModel(String modelName) {
        this.modelName = modelName;
    }

    @Override
    public ChatResponse call(Prompt prompt) {
        String userText = extractLastUserMessage(prompt);
        AssistantMessage assistantMessage = buildAssistantMessage(userText, prompt);
        return new ChatResponse(List.of(new Generation(assistantMessage)));
    }

    @Override
    public Flux<ChatResponse> stream(Prompt prompt) {
        ChatResponse response = call(prompt);
        return Flux.just(response);
    }

    private AssistantMessage buildAssistantMessage(String userText, Prompt prompt) {
        if (hasRecentToolResponse(prompt)) {
            String toolOutput = extractLastToolOutput(prompt);
            return new AssistantMessage("根据工具执行结果，答案是：" + toolOutput);
        }
        if (containsToolOptions(prompt) && shouldInvokeCalculator(userText)) {
            Matcher matcher = CALC_PATTERN.matcher(userText);
            String expression = matcher.find() ? matcher.group(1).replaceAll("\\s+", "") : "1+1";
            String args = "{\"expression\":\"" + expression + "\"}";
            AssistantMessage.ToolCall toolCall = new AssistantMessage.ToolCall(
                    "call_mock_calc", "function", "calculator", args);
            return new AssistantMessage("", Map.of(), List.of(toolCall));
        }
        if (containsToolOptions(prompt) && userText.toLowerCase().contains("search")) {
            String args = "{\"query\":\"" + userText.replace("\"", "'") + "\"}";
            AssistantMessage.ToolCall toolCall = new AssistantMessage.ToolCall(
                    "call_mock_search", "function", "web_search", args);
            return new AssistantMessage("", Map.of(), List.of(toolCall));
        }
        return new AssistantMessage("[Mock/" + modelName + "] " + userText);
    }

    private boolean hasRecentToolResponse(Prompt prompt) {
        List<Message> messages = prompt.getInstructions();
        if (messages.isEmpty()) {
            return false;
        }
        return messages.get(messages.size() - 1) instanceof ToolResponseMessage;
    }

    private String extractLastToolOutput(Prompt prompt) {
        List<Message> messages = prompt.getInstructions();
        Message last = messages.get(messages.size() - 1);
        if (last instanceof ToolResponseMessage toolMessage && !toolMessage.getResponses().isEmpty()) {
            return toolMessage.getResponses().get(0).responseData();
        }
        return last.getText();
    }

    private boolean containsToolOptions(Prompt prompt) {
        if (prompt.getOptions() instanceof ToolCallingChatOptions toolOptions) {
            return toolOptions.getToolCallbacks() != null && !toolOptions.getToolCallbacks().isEmpty();
        }
        return false;
    }

    private boolean shouldInvokeCalculator(String userText) {
        String lower = userText.toLowerCase();
        return lower.contains("计算")
                || lower.contains("calculate")
                || lower.contains("+")
                || lower.contains("*")
                || CALC_PATTERN.matcher(userText).find();
    }

    private String extractLastUserMessage(Prompt prompt) {
        List<Message> messages = prompt.getInstructions();
        for (int i = messages.size() - 1; i >= 0; i--) {
            Message message = messages.get(i);
            if (message instanceof UserMessage userMessage) {
                return userMessage.getText();
            }
        }
        return "";
    }
}
