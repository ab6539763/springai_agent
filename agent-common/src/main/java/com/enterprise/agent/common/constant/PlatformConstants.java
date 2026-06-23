package com.enterprise.agent.common.constant;

/**
 * 平台级常量定义。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
public final class PlatformConstants {

    /** 应用名称 */
    public static final String APPLICATION_NAME = "agent-platform";

    /** 默认 API 版本前缀 */
    public static final String API_V1_PREFIX = "/api/v1";

    /** 请求追踪 ID 请求头 */
    public static final String TRACE_ID_HEADER = "X-Trace-Id";

    /** MDC 中 traceId 的键名 */
    public static final String MDC_TRACE_ID_KEY = "traceId";

    /** Redis 刷新令牌前缀 */
    public static final String REFRESH_TOKEN_PREFIX = "auth:refresh:";

    /** 默认 Access Token 有效期（秒） */
    public static final long DEFAULT_ACCESS_TOKEN_EXPIRE_SECONDS = 900L;

    /** 默认 Refresh Token 有效期（秒） */
    public static final long DEFAULT_REFRESH_TOKEN_EXPIRE_SECONDS = 604800L;

    private PlatformConstants() {
        throw new UnsupportedOperationException("Utility class");
    }
}
