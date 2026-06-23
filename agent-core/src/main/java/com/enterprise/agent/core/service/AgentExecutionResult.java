package com.enterprise.agent.core.service;

import com.enterprise.agent.core.stream.StreamEvent;
import lombok.Builder;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * Agent 执行结果。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Data
@Builder
public class AgentExecutionResult {

    private String sessionId;
    private String agentCode;
    private String answer;
    private int rounds;
    private long durationMs;

    @Builder.Default
    private List<StreamEvent> trace = new ArrayList<>();
}
