package com.enterprise.agent.core.tool;

import com.enterprise.agent.common.enums.ErrorCode;
import com.enterprise.agent.common.exception.BizException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.function.FunctionToolCallback;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 工具注册中心，支持内置工具与自定义工具扩展。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Slf4j
@Component
public class ToolRegistry {

    private final Map<String, AgentTool> tools = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper;

    public ToolRegistry(List<AgentTool> builtinTools, ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        builtinTools.forEach(tool -> register(tool));
    }

    public void register(AgentTool tool) {
        tools.put(tool.getCode(), tool);
        log.info("Registered tool: {}", tool.getCode());
    }

    public AgentTool getRequired(String code) {
        AgentTool tool = tools.get(code);
        if (tool == null) {
            throw new BizException(ErrorCode.TOOL_NOT_FOUND, "工具不存在: " + code);
        }
        return tool;
    }

    public ToolResult execute(String toolCode, ToolExecutionContext context, String argumentsJson) {
        AgentTool tool = getRequired(toolCode);
        try {
            Map<String, Object> args = objectMapper.readValue(argumentsJson, new TypeReference<>() {});
            ToolResult result = tool.execute(context, args);
            if (!result.isSuccess()) {
                throw new BizException(ErrorCode.TOOL_EXECUTION_ERROR, result.getErrorMessage());
            }
            return result;
        } catch (BizException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new BizException(ErrorCode.TOOL_EXECUTION_ERROR, ex.getMessage());
        }
    }

    public List<ToolCallback> resolveToolCallbacks(List<String> toolCodes, ToolExecutionContext context) {
        List<ToolCallback> callbacks = new ArrayList<>();
        for (String code : toolCodes) {
            AgentTool tool = getRequired(code);
            callbacks.add(FunctionToolCallback.builder(tool.getCode(), (String args) -> {
                ToolResult result = execute(code, context, args);
                return result.getOutput();
            })
                    .description(tool.getDescription())
                    .inputType(String.class)
                    .build());
        }
        return callbacks;
    }

    public Map<String, AgentTool> listTools() {
        return Map.copyOf(tools);
    }
}
