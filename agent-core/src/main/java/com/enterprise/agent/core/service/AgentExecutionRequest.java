package com.enterprise.agent.core.service;

import lombok.Builder;
import lombok.Data;

/**
 * Agent 执行请求。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Data
@Builder
public class AgentExecutionRequest {

    private String agentCode;
    private String sessionId;
    private String message;
    private Long userId;
    private boolean stream;
}
