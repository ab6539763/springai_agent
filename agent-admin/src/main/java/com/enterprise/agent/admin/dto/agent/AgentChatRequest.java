package com.enterprise.agent.admin.dto.agent;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * Agent 对话请求 DTO。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Data
public class AgentChatRequest {

    @NotBlank(message = "agentCode 不能为空")
    private String agentCode;

    private String sessionId;

    @NotBlank(message = "message 不能为空")
    private String message;
}
