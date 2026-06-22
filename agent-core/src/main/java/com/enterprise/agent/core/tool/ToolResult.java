package com.enterprise.agent.core.tool;

import lombok.Builder;
import lombok.Data;

/**
 * 工具执行结果。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Data
@Builder
public class ToolResult {

    private boolean success;
    private String output;
    private String errorMessage;
    private long durationMs;

    public static ToolResult success(String output, long durationMs) {
        return ToolResult.builder().success(true).output(output).durationMs(durationMs).build();
    }

    public static ToolResult failure(String errorMessage, long durationMs) {
        return ToolResult.builder().success(false).errorMessage(errorMessage).durationMs(durationMs).build();
    }
}
