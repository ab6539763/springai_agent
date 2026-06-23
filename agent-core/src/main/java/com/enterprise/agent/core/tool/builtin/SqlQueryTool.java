package com.enterprise.agent.core.tool.builtin;

import com.enterprise.agent.core.tool.AgentTool;
import com.enterprise.agent.core.tool.ToolExecutionContext;
import com.enterprise.agent.core.tool.ToolResult;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * 内置只读 SQL 查询工具。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Component
@RequiredArgsConstructor
public class SqlQueryTool implements AgentTool {

    private static final Pattern SELECT_ONLY = Pattern.compile(
            "^\\s*select\\s+.+", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);

    private final JdbcTemplate jdbcTemplate;

    @Override
    public String getCode() {
        return "sql_query";
    }

    @Override
    public String getName() {
        return "SQL 查询";
    }

    @Override
    public String getDescription() {
        return "执行只读 SELECT 查询，参数 sql(必填)，仅允许 SELECT 语句，最多返回 50 行";
    }

    @Override
    public ToolResult execute(ToolExecutionContext context, Map<String, Object> arguments) {
        long start = System.currentTimeMillis();
        try {
            Object sqlObj = arguments.get("sql");
            if (sqlObj == null) {
                return ToolResult.failure("缺少参数 sql", System.currentTimeMillis() - start);
            }
            String sql = sqlObj.toString().trim();
            if (!SELECT_ONLY.matcher(sql).matches()) {
                return ToolResult.failure("仅允许 SELECT 查询", System.currentTimeMillis() - start);
            }
            if (sql.contains(";")) {
                return ToolResult.failure("不允许多语句执行", System.currentTimeMillis() - start);
            }
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql + " LIMIT 50");
            return ToolResult.success(rows.toString(), System.currentTimeMillis() - start);
        } catch (Exception ex) {
            return ToolResult.failure(ex.getMessage(), System.currentTimeMillis() - start);
        }
    }
}
