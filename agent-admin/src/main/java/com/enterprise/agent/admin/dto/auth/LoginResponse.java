package com.enterprise.agent.admin.dto.auth;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * 登录成功响应 DTO。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Data
@Builder
public class LoginResponse {

    private String accessToken;
    private String refreshToken;
    private String tokenType;
    private long expiresIn;
    private long refreshExpiresIn;
    private UserProfile user;

    @Data
    @Builder
    public static class UserProfile {
        private Long id;
        private String username;
        private String nickname;
        private String email;
        private List<String> roles;
        private List<String> permissions;
    }
}
