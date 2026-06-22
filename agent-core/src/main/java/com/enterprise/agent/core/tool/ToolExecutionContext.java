package com.enterprise.agent.core.tool;

import com.enterprise.agent.core.agent.RagBinding;
import lombok.Builder;
import lombok.Data;

/**
 * 工具执行上下文。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Data
@Builder
public class ToolExecutionContext {

    private String sessionId;
    private String agentCode;
    private Long userId;
    private RagBinding ragBinding;
}
