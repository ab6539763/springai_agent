package com.enterprise.agent;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 企业级 AI Agent 平台主启动类。
 * <p>
 * 启用虚拟线程以提升高并发 I/O 场景下的吞吐量。
 * </p>
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@SpringBootApplication(scanBasePackages = "com.enterprise.agent")
public class AgentPlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(AgentPlatformApplication.class, args);
    }
}
