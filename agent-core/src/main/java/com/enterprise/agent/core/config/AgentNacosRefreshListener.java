package com.enterprise.agent.core.config;

import com.enterprise.agent.core.agent.AgentRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.endpoint.event.RefreshEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

/**
 * Nacos 配置刷新时热更新 Agent 注册表。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AgentNacosRefreshListener implements ApplicationListener<RefreshEvent> {

    private final AgentRegistry agentRegistry;

    @Override
    public void onApplicationEvent(RefreshEvent event) {
        log.info("Nacos config refreshed, reloading agents...");
        agentRegistry.refresh();
    }
}
