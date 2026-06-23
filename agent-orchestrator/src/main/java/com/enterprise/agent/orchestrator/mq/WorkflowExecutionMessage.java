package com.enterprise.agent.orchestrator.mq;

import lombok.Builder;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Map;

/**
 * 工作流异步执行触发消息。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Data
@Builder
public class WorkflowExecutionMessage implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String executionId;
    private Long workflowId;
    private String workflowCode;
    private String dagJson;
    private Map<String, Object> input;
    private Long userId;
}
