package com.enterprise.agent;

import com.enterprise.agent.common.constant.PlatformConstants;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 平台启动冒烟测试 - 验证 Spring 上下文可加载。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@SpringBootTest
class AgentPlatformApplicationTest {

    @Test
    void contextLoads() {
        assertEquals("agent-platform", PlatformConstants.APPLICATION_NAME);
    }
}
