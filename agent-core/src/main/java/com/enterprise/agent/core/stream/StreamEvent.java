package com.enterprise.agent.core.stream;

import lombok.Builder;
import lombok.Data;

/**
 * SSE 流式事件。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Data
@Builder
public class StreamEvent {

    private StreamEventType type;
    private int round;
    private String content;
    private String toolName;
    private Object data;

    public static StreamEvent thinking(int round, String content) {
        return StreamEvent.builder().type(StreamEventType.THINKING).round(round).content(content).build();
    }

    public static StreamEvent toolCall(int round, String toolName, Object data) {
        return StreamEvent.builder().type(StreamEventType.TOOL_CALL).round(round).toolName(toolName).data(data).build();
    }

    public static StreamEvent toolResult(int round, String toolName, Object data) {
        return StreamEvent.builder().type(StreamEventType.TOOL_RESULT).round(round).toolName(toolName).data(data).build();
    }

    public static StreamEvent token(String content) {
        return StreamEvent.builder().type(StreamEventType.TOKEN).content(content).build();
    }

    public static StreamEvent done(String content) {
        return StreamEvent.builder().type(StreamEventType.DONE).content(content).build();
    }

    public static StreamEvent error(String content) {
        return StreamEvent.builder().type(StreamEventType.ERROR).content(content).build();
    }
}
