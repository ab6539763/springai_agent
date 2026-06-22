package com.enterprise.agent.llm.config;

import com.enterprise.agent.llm.router.LlmModelRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.endpoint.event.RefreshEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

/**
 * 监听 Nacos 配置刷新事件，热更新 LLM 模型注册表。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class NacosConfigRefreshListener implements ApplicationListener<RefreshEvent> {

    private final LlmModelRegistry llmModelRegistry;

    @Override
    public void onApplicationEvent(RefreshEvent event) {
        log.info("Nacos config refreshed, reloading LLM models...");
        llmModelRegistry.refresh();
    }
}
