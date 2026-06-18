package com.enterprise.agent.core.config;

import com.enterprise.agent.core.agent.AgentDefinition;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Agent 定义配置，从 Nacos 加载。
 * <p>
 * Nacos DataId 建议：{@code agent-agents.yaml}，Group：{@code AGENT_PLATFORM}
 * </p>
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Data
@Component
@ConfigurationProperties(prefix = "agent.agents")
public class AgentsProperties {

    private Map<String, AgentDefinition> definitions = new LinkedHashMap<>();
}
