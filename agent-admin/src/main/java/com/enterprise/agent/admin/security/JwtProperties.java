package com.enterprise.agent.admin.security;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * JWT 配置属性。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Data
@Component
@ConfigurationProperties(prefix = "agent.security.jwt")
public class JwtProperties {

    /** JWT 签名密钥（生产环境必须通过环境变量注入） */
    private String secret = "change-me-in-production-use-at-least-256-bits-secret-key!!";

    /** Access Token 有效期（秒） */
    private long accessTokenExpireSeconds = 900L;

    /** Refresh Token 有效期（秒） */
    private long refreshTokenExpireSeconds = 604800L;

    /** 签发者 */
    private String issuer = "agent-platform";
}
