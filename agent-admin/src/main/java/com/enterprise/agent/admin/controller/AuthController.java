package com.enterprise.agent.admin.controller;

import com.enterprise.agent.admin.dto.auth.LoginRequest;
import com.enterprise.agent.admin.dto.auth.LoginResponse;
import com.enterprise.agent.admin.dto.auth.RefreshTokenRequest;
import com.enterprise.agent.admin.security.SecurityUserDetails;
import com.enterprise.agent.admin.service.AuthService;
import com.enterprise.agent.common.result.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证接口：登录、刷新、登出、当前用户。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Tag(name = "认证管理", description = "登录、令牌刷新、登出")
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return Result.success(authService.login(request));
    }

    @Operation(summary = "刷新访问令牌")
    @PostMapping("/refresh")
    public Result<LoginResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return Result.success(authService.refresh(request.getRefreshToken()));
    }

    @Operation(summary = "用户登出")
    @PostMapping("/logout")
    public Result<Void> logout(@RequestBody(required = false) RefreshTokenRequest request) {
        if (request != null) {
            authService.logout(request.getRefreshToken());
        }
        return Result.success();
    }

    @Operation(summary = "获取当前登录用户信息")
    @GetMapping("/me")
    public Result<LoginResponse.UserProfile> me(@AuthenticationPrincipal SecurityUserDetails user) {
        return Result.success(authService.currentUser(user));
    }
}
