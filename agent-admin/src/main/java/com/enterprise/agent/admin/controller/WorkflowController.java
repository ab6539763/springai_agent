package com.enterprise.agent.admin.controller;

import com.enterprise.agent.admin.dto.workflow.WorkflowCreateRequest;
import com.enterprise.agent.admin.dto.workflow.WorkflowExecuteRequest;
import com.enterprise.agent.admin.dto.workflow.WorkflowExecutionResponse;
import com.enterprise.agent.admin.dto.workflow.WorkflowResponse;
import com.enterprise.agent.admin.security.SecurityUserDetails;
import com.enterprise.agent.admin.service.WorkflowService;
import com.enterprise.agent.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 工作流编排管理接口。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Tag(name = "工作流编排", description = "工作流定义、执行与状态查询")
@RestController
@RequestMapping("/api/v1/workflows")
@RequiredArgsConstructor
public class WorkflowController {

    private final WorkflowService workflowService;

    @Operation(summary = "创建工作流")
    @SecurityRequirement(name = "BearerAuth")
    @PreAuthorize("hasAuthority('workflow:create')")
    @PostMapping
    public Result<WorkflowResponse> create(@Valid @RequestBody WorkflowCreateRequest request,
                                         @AuthenticationPrincipal SecurityUserDetails user) {
        return Result.success(workflowService.create(request, user.getUserId()));
    }

    @Operation(summary = "工作流列表")
    @SecurityRequirement(name = "BearerAuth")
    @PreAuthorize("hasAuthority('workflow:read')")
    @GetMapping
    public Result<List<WorkflowResponse>> list() {
        return Result.success(workflowService.listAll());
    }

    @Operation(summary = "工作流详情")
    @SecurityRequirement(name = "BearerAuth")
    @PreAuthorize("hasAuthority('workflow:read')")
    @GetMapping("/{id}")
    public Result<WorkflowResponse> detail(@PathVariable Long id) {
        return Result.success(workflowService.getById(id));
    }

    @Operation(summary = "执行工作流")
    @SecurityRequirement(name = "BearerAuth")
    @PreAuthorize("hasAuthority('workflow:execute')")
    @PostMapping("/{id}/execute")
    public Result<WorkflowExecutionResponse> execute(@PathVariable Long id,
                                                   @RequestBody WorkflowExecuteRequest request,
                                                   @AuthenticationPrincipal SecurityUserDetails user) {
        return Result.success(workflowService.execute(id, request, user.getUserId()));
    }

    @Operation(summary = "查询执行状态")
    @SecurityRequirement(name = "BearerAuth")
    @PreAuthorize("hasAuthority('workflow:read')")
    @GetMapping("/executions/{executionId}")
    public Result<WorkflowExecutionResponse> execution(@PathVariable String executionId) {
        return Result.success(workflowService.getExecution(executionId));
    }

    @Operation(summary = "工作流执行历史")
    @SecurityRequirement(name = "BearerAuth")
    @PreAuthorize("hasAuthority('workflow:read')")
    @GetMapping("/{id}/executions")
    public Result<List<WorkflowExecutionResponse>> executions(@PathVariable Long id) {
        return Result.success(workflowService.listExecutions(id));
    }
}
