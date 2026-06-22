package com.enterprise.agent.core.react;

import com.enterprise.agent.common.enums.ErrorCode;
import com.enterprise.agent.common.exception.BizException;
import com.enterprise.agent.core.agent.AgentDefinition;
import com.enterprise.agent.core.agent.AgentRegistry;
import com.enterprise.agent.core.agent.RagBinding;
import com.enterprise.agent.core.memory.ConversationMemory;
import com.enterprise.agent.core.rag.RagContextProvider;
import com.enterprise.agent.core.service.AgentExecutionRequest;
import com.enterprise.agent.core.service.AgentExecutionResult;
import com.enterprise.agent.core.stream.StreamEvent;
import com.enterprise.agent.core.tool.ToolExecutionContext;
import com.enterprise.agent.core.tool.ToolRegistry;
import com.enterprise.agent.core.tool.ToolResult;
import com.enterprise.agent.llm.service.LlmService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.ToolResponseMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.model.tool.ToolCallingChatOptions;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import reactor.core.publisher.Flux;
import reactor.core.publisher.FluxSink;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Consumer;

/**
 * ReAct 推理引擎：LLM 推理 + Tool Calling 循环。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ReActEngine {

    private final AgentRegistry agentRegistry;
    private final ToolRegistry toolRegistry;
    private final LlmService llmService;
    private final ConversationMemory conversationMemory;
    private final ObjectProvider<RagContextProvider> ragContextProvider;

    public AgentExecutionResult execute(AgentExecutionRequest request) {
        return executeInternal(request, null);
    }

    public Flux<StreamEvent> executeStream(AgentExecutionRequest request) {
        return Flux.create(sink -> {
            try {
                executeInternal(request, sink::next);
                sink.complete();
            } catch (Exception ex) {
                sink.next(StreamEvent.error(ex.getMessage()));
                sink.error(ex);
            }
        });
    }

    private AgentExecutionResult executeInternal(AgentExecutionRequest request, Consumer<StreamEvent> emitter) {
        Instant start = Instant.now();
        AgentDefinition agent = agentRegistry.getRequired(request.getAgentCode());
        String sessionId = StringUtils.hasText(request.getSessionId())
                ? request.getSessionId()
                : UUID.randomUUID().toString().replace("-", "");

        List<Message> messages = new ArrayList<>(conversationMemory.load(sessionId));
        if (messages.isEmpty()) {
            messages.add(new SystemMessage(agent.getSystemPrompt()));
        }
        appendRagContext(messages, agent, request.getMessage());
        messages.add(new UserMessage(request.getMessage()));

        ToolExecutionContext toolContext = ToolExecutionContext.builder()
                .sessionId(sessionId)
                .agentCode(agent.getAgentCode())
                .userId(request.getUserId())
                .ragBinding(agent.getRag())
                .build();

        List<ToolCallback> toolCallbacks = agent.getTools().isEmpty()
                ? List.of()
                : toolRegistry.resolveToolCallbacks(agent.getTools(), toolContext);

        ChatOptions options = ToolCallingChatOptions.builder()
                .toolCallbacks(toolCallbacks)
                .internalToolExecutionEnabled(false)
                .build();

        List<StreamEvent> trace = new ArrayList<>();
        String finalAnswer = null;
        int round = 0;
        int maxRounds = agent.getReact().getMaxRounds();

        try {
            while (round < maxRounds) {
                round++;
                emit(emitter, StreamEvent.thinking(round, "第 " + round + " 轮推理开始"));
                ChatResponse response;
                try {
                    response = CompletableFuture
                            .supplyAsync(() -> llmService.chat(agent.getModelRef(), messages, options))
                            .orTimeout(agent.getReact().getTimeoutSeconds(), TimeUnit.SECONDS)
                            .get();
                } catch (java.util.concurrent.ExecutionException ex) {
                    Throwable cause = ex.getCause();
                    if (cause instanceof TimeoutException) {
                        throw new BizException(ErrorCode.AGENT_EXECUTION_TIMEOUT);
                    }
                    throw new BizException(ErrorCode.LLM_CALL_FAILED, cause != null ? cause.getMessage() : ex.getMessage());
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    throw new BizException(ErrorCode.LLM_CALL_FAILED, "推理被中断");
                }

                AssistantMessage assistantMessage = extractAssistantMessage(response);
                messages.add(assistantMessage);

                if (assistantMessage.hasToolCalls()) {
                    for (AssistantMessage.ToolCall toolCall : assistantMessage.getToolCalls()) {
                        emit(emitter, StreamEvent.toolCall(round, toolCall.name(), toolCall.arguments()));
                        trace.add(StreamEvent.toolCall(round, toolCall.name(), toolCall.arguments()));

                        ToolResult toolResult = toolRegistry.execute(
                                toolCall.name(), toolContext, toolCall.arguments());
                        String toolOutput = toolResult.getOutput();
                        messages.add(new ToolResponseMessage(List.of(
                                new ToolResponseMessage.ToolResponse(
                                        toolCall.id(), toolCall.name(), toolOutput))));
                        emit(emitter, StreamEvent.toolResult(round, toolCall.name(), toolOutput));
                        trace.add(StreamEvent.toolResult(round, toolCall.name(), toolOutput));
                    }
                    continue;
                }

                finalAnswer = assistantMessage.getText();
                emit(emitter, StreamEvent.token(finalAnswer));
                break;
            }

            if (finalAnswer == null) {
                throw new BizException(ErrorCode.AGENT_MAX_ROUNDS_EXCEEDED);
            }

            conversationMemory.save(sessionId, messages);
            emit(emitter, StreamEvent.done(finalAnswer));

            return AgentExecutionResult.builder()
                    .sessionId(sessionId)
                    .agentCode(agent.getAgentCode())
                    .answer(finalAnswer)
                    .rounds(round)
                    .durationMs(Duration.between(start, Instant.now()).toMillis())
                    .trace(trace)
                    .build();
        } catch (BizException ex) {
            emit(emitter, StreamEvent.error(ex.getMessage()));
            throw ex;
        } catch (Exception ex) {
            log.error("Agent execution failed", ex);
            emit(emitter, StreamEvent.error(ex.getMessage()));
            throw new BizException(ErrorCode.LLM_CALL_FAILED, ex.getMessage());
        }
    }

    private AssistantMessage extractAssistantMessage(ChatResponse response) {
        Generation generation = response.getResult();
        if (generation == null || !(generation.getOutput() instanceof AssistantMessage assistantMessage)) {
            throw new BizException(ErrorCode.LLM_CALL_FAILED, "LLM 返回为空");
        }
        return assistantMessage;
    }

    private void emit(Consumer<StreamEvent> emitter, StreamEvent event) {
        if (emitter != null) {
            emitter.accept(event);
        }
    }

    private void appendRagContext(List<Message> messages, AgentDefinition agent, String userMessage) {
        RagBinding rag = agent.getRag();
        if (rag == null || !rag.isEnabled() || !rag.isInjectContext() || !StringUtils.hasText(rag.getKbCode())) {
            return;
        }
        RagContextProvider provider = ragContextProvider.getIfAvailable();
        if (provider == null) {
            return;
        }
        String ragContext = provider.buildContext(rag, userMessage);
        if (StringUtils.hasText(ragContext)) {
            messages.add(new SystemMessage(ragContext));
        }
    }
}
