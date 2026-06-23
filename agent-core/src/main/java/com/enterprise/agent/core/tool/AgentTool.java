package com.enterprise.agent.core.tool;

import java.util.Map;

/**
 * Agent 工具接口。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
public interface AgentTool {

    /** 工具编码 */
    String getCode();

    /** 工具名称 */
    String getName();

    /** 工具描述（供 LLM 理解） */
    String getDescription();

    /** 执行工具 */
    ToolResult execute(ToolExecutionContext context, Map<String, Object> arguments);
}
