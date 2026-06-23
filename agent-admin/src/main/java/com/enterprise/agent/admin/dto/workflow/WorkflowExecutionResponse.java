package com.enterprise.agent.admin.dto.workflow;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class WorkflowExecutionResponse {

    private String executionId;
    private Long workflowId;
    private String workflowCode;
    private String status;
    private String finalOutput;
    private Object context;
    private Object result;
    private String errorMessage;
    private LocalDateTime startedAt;
    private LocalDateTime finishedAt;
}
