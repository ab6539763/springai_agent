package com.enterprise.agent.admin.controller;

import com.enterprise.agent.admin.dto.agent.AgentChatRequest;
import com.enterprise.agent.admin.security.SecurityUserDetails;
import com.enterprise.agent.common.result.Result;
import com.enterprise.agent.core.agent.AgentDefinition;
import com.enterprise.agent.core.agent.AgentRegistry;
import com.enterprise.agent.core.react.ReActEngine;
import com.enterprise.agent.core.service.AgentExecutionRequest;
import com.enterprise.agent.core.service.AgentExecutionResult;
import com.enterprise.agent.core.stream.StreamEvent;
import com.enterprise.agent.llm.model.LlmModelConfig;
import com.enterprise.agent.llm.router.LlmModelRegistry;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;

/**
 * Agent 对话与配置查询接口。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Tag(name = "Agent 对话", description = "Agent 同步/流式对话、配置查询")
@RestController
@RequestMapping("/api/v1/agents")
@RequiredArgsConstructor
public class AgentChatController {

    private final ReActEngine reActEngine;
    private final AgentRegistry agentRegistry;
    private final LlmModelRegistry llmModelRegistry;

    @Operation(summary = "同步对话")
    @SecurityRequirement(name = "BearerAuth")
    @PreAuthorize("hasAuthority('agent:debug')")
    @PostMapping("/chat")
    public Result<AgentExecutionResult> chat(@Valid @RequestBody AgentChatRequest request,
                                             @AuthenticationPrincipal SecurityUserDetails user) {
        AgentExecutionResult result = reActEngine.execute(toExecutionRequest(request, user));
        return Result.success(result);
    }

    @Operation(summary = "流式对话（SSE）")
    @SecurityRequirement(name = "BearerAuth")
    @PreAuthorize("hasAuthority('agent:debug')")
    @PostMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter chatStream(@Valid @RequestBody AgentChatRequest request,
                                 @AuthenticationPrincipal SecurityUserDetails user) {
        SseEmitter emitter = new SseEmitter(120_000L);
        reActEngine.executeStream(toExecutionRequest(request, user))
                .subscribe(
                        event -> {
                            try {
                                emitter.send(SseEmitter.event()
                                        .name(event.getType().name())
                                        .data(event));
                            } catch (IOException ex) {
                                emitter.completeWithError(ex);
                            }
                        },
                        emitter::completeWithError,
                        emitter::complete
                );
        return emitter;
    }

    @Operation(summary = "查询 Agent 列表（Nacos 配置）")
    @SecurityRequirement(name = "BearerAuth")
    @PreAuthorize("hasAuthority('agent:read')")
    @GetMapping
    public Result<List<AgentDefinition>> listAgents() {
        return Result.success(agentRegistry.listAgents().values().stream().toList());
    }

    @Operation(summary = "查询 LLM 模型列表（Nacos 配置）")
    @SecurityRequirement(name = "BearerAuth")
    @PreAuthorize("hasAuthority('model:read')")
    @GetMapping("/models")
    public Result<List<LlmModelConfig>> listModels() {
        return Result.success(llmModelRegistry.listModelConfigs().values().stream().toList());
    }

    private AgentExecutionRequest toExecutionRequest(AgentChatRequest request, SecurityUserDetails user) {
        return AgentExecutionRequest.builder()
                .agentCode(request.getAgentCode())
                .sessionId(request.getSessionId())
                .message(request.getMessage())
                .userId(user.getUserId())
                .stream(false)
                .build();
    }
}
