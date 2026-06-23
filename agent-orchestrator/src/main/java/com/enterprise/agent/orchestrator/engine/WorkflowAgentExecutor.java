package com.enterprise.agent.orchestrator.engine;

import com.enterprise.agent.core.service.AgentExecutionResult;

/**
 * 工作流中 Agent 任务执行器，由 admin 模块桥接 ReActEngine。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
public interface WorkflowAgentExecutor {

    AgentExecutionResult execute(String agentCode, String message, Long userId, String sessionId);
}
