package com.enterprise.agent.core.tool.builtin;

import com.enterprise.agent.core.tool.AgentTool;
import com.enterprise.agent.core.tool.ToolExecutionContext;
import com.enterprise.agent.core.tool.ToolResult;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 内置网络搜索工具（Mock 实现，可替换为真实搜索 API）。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Component
public class WebSearchTool implements AgentTool {

    @Override
    public String getCode() {
        return "web_search";
    }

    @Override
    public String getName() {
        return "网络搜索";
    }

    @Override
    public String getDescription() {
        return "搜索互联网信息，参数 query(必填)";
    }

    @Override
    public ToolResult execute(ToolExecutionContext context, Map<String, Object> arguments) {
        long start = System.currentTimeMillis();
        Object queryObj = arguments.get("query");
        if (queryObj == null) {
            return ToolResult.failure("缺少参数 query", System.currentTimeMillis() - start);
        }
        String query = queryObj.toString();
        String mockResult = """
                [Mock Search Results]
                1. %s - 相关概述与摘要信息（离线 Mock）
                2. %s 最新动态 - 示例搜索结果
                """.formatted(query, query);
        return ToolResult.success(mockResult, System.currentTimeMillis() - start);
    }
}
