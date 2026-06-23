package com.enterprise.agent.admin.dto.workflow;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Map;

@Data
public class WorkflowCreateRequest {

    @NotBlank
    private String workflowCode;

    @NotBlank
    private String name;

    private String description;

    @NotNull
    private Map<String, Object> dag;
}
