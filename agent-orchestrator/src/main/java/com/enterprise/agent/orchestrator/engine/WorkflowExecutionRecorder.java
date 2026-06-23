package com.enterprise.agent.orchestrator.engine;

import com.enterprise.agent.orchestrator.workflow.model.WorkflowContext;
import com.enterprise.agent.orchestrator.workflow.model.WorkflowExecutionResult;

/**
 * 工作流执行状态记录器，由 admin 模块实现持久化。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
public interface WorkflowExecutionRecorder {

    void markCompleted(String executionId, WorkflowExecutionResult result);

    void markFailed(String executionId, String errorMessage, WorkflowContext context);
}
