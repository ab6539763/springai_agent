package com.enterprise.agent.core.tool.builtin;

import com.enterprise.agent.core.tool.ToolExecutionContext;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CalculatorToolTest {

    private final CalculatorTool calculatorTool = new CalculatorTool();

    @Test
    void shouldCalculateExpression() {
        var result = calculatorTool.execute(
                ToolExecutionContext.builder().sessionId("s1").build(),
                Map.of("expression", "1+2*3"));
        assertTrue(result.isSuccess());
        assertEquals("7.0", result.getOutput());
    }
}
