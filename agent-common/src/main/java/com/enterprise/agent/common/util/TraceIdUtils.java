package com.enterprise.agent.common.util;

import com.enterprise.agent.common.constant.PlatformConstants;
import org.slf4j.MDC;

import java.util.UUID;

/**
 * 链路追踪 ID 工具类。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
public final class TraceIdUtils {

    private TraceIdUtils() {
        throw new UnsupportedOperationException("Utility class");
    }

    public static String generateTraceId() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    public static void setTraceId(String traceId) {
        MDC.put(PlatformConstants.MDC_TRACE_ID_KEY, traceId);
    }

    public static String currentTraceId() {
        return MDC.get(PlatformConstants.MDC_TRACE_ID_KEY);
    }

    public static void clear() {
        MDC.remove(PlatformConstants.MDC_TRACE_ID_KEY);
    }
}
