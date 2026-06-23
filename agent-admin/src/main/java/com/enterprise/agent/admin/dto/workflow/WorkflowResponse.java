package com.enterprise.agent.admin.dto.workflow;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class WorkflowResponse {

    private Long id;
    private String workflowCode;
    private String name;
    private String description;
    private Object dag;
    private String status;
    private Integer version;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
