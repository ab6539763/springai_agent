package com.enterprise.agent.admin.controller;

import com.enterprise.agent.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 健康检查与受保护接口探针。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Tag(name = "系统探针", description = "基础健康与权限探针")
@RestController
@RequestMapping("/api/v1/system")
public class SystemController {

    @Operation(summary = "公开探针")
    @GetMapping("/ping")
    public Result<Map<String, String>> ping() {
        return Result.success(Map.of("status", "ok", "phase", "2"));
    }

    @Operation(summary = "需认证探针")
    @SecurityRequirement(name = "BearerAuth")
    @GetMapping("/secured-ping")
    public Result<Map<String, String>> securedPing() {
        return Result.success(Map.of("status", "authenticated"));
    }

    @Operation(summary = "需 dashboard:read 权限探针")
    @SecurityRequirement(name = "BearerAuth")
    @PreAuthorize("hasAuthority('dashboard:read')")
    @GetMapping("/admin-ping")
    public Result<Map<String, String>> adminPing() {
        return Result.success(Map.of("status", "authorized"));
    }
}
