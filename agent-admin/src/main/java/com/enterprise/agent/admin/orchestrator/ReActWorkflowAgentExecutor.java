package com.enterprise.agent.admin.orchestrator;

import com.enterprise.agent.core.service.AgentExecutionRequest;
import com.enterprise.agent.core.service.AgentExecutionResult;
import com.enterprise.agent.orchestrator.engine.WorkflowAgentExecutor;
import com.enterprise.agent.core.react.ReActEngine;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 桥接 ReActEngine 的工作流 Agent 执行器。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Component
@RequiredArgsConstructor
public class ReActWorkflowAgentExecutor implements WorkflowAgentExecutor {

    private final ReActEngine reActEngine;

    @Override
    public AgentExecutionResult execute(String agentCode, String message, Long userId, String sessionId) {
        return reActEngine.execute(AgentExecutionRequest.builder()
                .agentCode(agentCode)
                .message(message)
                .userId(userId)
                .sessionId(sessionId)
                .stream(false)
                .build());
    }
}
