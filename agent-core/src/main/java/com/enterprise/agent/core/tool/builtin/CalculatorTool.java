package com.enterprise.agent.core.tool.builtin;

import com.enterprise.agent.core.tool.AgentTool;
import com.enterprise.agent.core.tool.ToolExecutionContext;
import com.enterprise.agent.core.tool.ToolResult;
import net.objecthunter.exp4j.Expression;
import net.objecthunter.exp4j.ExpressionBuilder;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 内置计算器工具。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Component
public class CalculatorTool implements AgentTool {

    @Override
    public String getCode() {
        return "calculator";
    }

    @Override
    public String getName() {
        return "计算器";
    }

    @Override
    public String getDescription() {
        return "执行数学表达式计算，参数 expression 为表达式字符串，如 1+2*3";
    }

    @Override
    public ToolResult execute(ToolExecutionContext context, Map<String, Object> arguments) {
        long start = System.currentTimeMillis();
        try {
            Object expressionObj = arguments.get("expression");
            if (expressionObj == null) {
                return ToolResult.failure("缺少参数 expression", System.currentTimeMillis() - start);
            }
            String expression = expressionObj.toString().trim();
            Expression exp = new ExpressionBuilder(expression).build();
            double result = exp.evaluate();
            return ToolResult.success(String.valueOf(result), System.currentTimeMillis() - start);
        } catch (Exception ex) {
            return ToolResult.failure(ex.getMessage(), System.currentTimeMillis() - start);
        }
    }
}
