package com.enterprise.agent.core.agent;

import com.enterprise.agent.common.enums.ErrorCode;
import com.enterprise.agent.common.exception.BizException;
import com.enterprise.agent.core.config.AgentsProperties;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Agent 注册表，支持 Nacos 热刷新。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Slf4j
@Component
@RefreshScope
@RequiredArgsConstructor
public class AgentRegistry {

    private final AgentsProperties agentsProperties;
    private final Map<String, AgentDefinition> agents = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        refresh();
    }

    public void refresh() {
        agents.clear();
        agentsProperties.getDefinitions().forEach((code, definition) -> {
            definition.setAgentCode(code);
            if (definition.isEnabled()) {
                agents.put(code, definition);
                log.info("Registered agent: code={}, model={}, tools={}",
                        code, definition.getModelRef(), definition.getTools());
            }
        });
    }

    public AgentDefinition getRequired(String agentCode) {
        AgentDefinition definition = agents.get(agentCode);
        if (definition == null) {
            throw new BizException(ErrorCode.AGENT_NOT_FOUND, "Agent 不存在: " + agentCode);
        }
        return definition;
    }

    public Map<String, AgentDefinition> listAgents() {
        return Map.copyOf(agents);
    }
}
