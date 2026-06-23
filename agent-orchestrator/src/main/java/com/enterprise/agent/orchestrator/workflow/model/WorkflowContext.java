package com.enterprise.agent.orchestrator.workflow.model;

import lombok.Data;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 工作流运行时上下文。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Data
public class WorkflowContext {

    private Map<String, Object> input = new LinkedHashMap<>();

    private Map<String, StepResult> steps = new LinkedHashMap<>();

    private String finalOutput;

    public void putStep(String nodeId, StepResult result) {
        steps.put(nodeId, result);
        if (result.isSuccess() && result.getOutput() != null) {
            finalOutput = result.getOutput();
        }
    }
}
