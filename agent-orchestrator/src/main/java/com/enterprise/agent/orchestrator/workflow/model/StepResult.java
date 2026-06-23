package com.enterprise.agent.orchestrator.workflow.model;

import lombok.Builder;
import lombok.Data;

/**
 * 单步执行结果。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Data
@Builder
public class StepResult {

    private String nodeId;
    private String nodeType;
    private String agentCode;
    private String output;
    private long durationMs;
    private boolean success;
    private String errorMessage;
}
