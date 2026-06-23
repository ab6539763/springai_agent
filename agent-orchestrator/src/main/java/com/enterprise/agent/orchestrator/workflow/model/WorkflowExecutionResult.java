package com.enterprise.agent.orchestrator.workflow.model;

import lombok.Builder;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 工作流执行结果。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Data
@Builder
public class WorkflowExecutionResult {

    private String executionId;
    private String workflowCode;
    private String status;
    private String finalOutput;
    private long durationMs;

    @Builder.Default
    private List<StepResult> steps = new ArrayList<>();

    private WorkflowContext context;
    private String errorMessage;
}
