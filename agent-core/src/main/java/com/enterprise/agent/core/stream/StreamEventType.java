package com.enterprise.agent.core.stream;

/**
 * Agent 流式事件类型。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
public enum StreamEventType {

    THINKING,
    TOOL_CALL,
    TOOL_RESULT,
    TOKEN,
    DONE,
    ERROR
}
