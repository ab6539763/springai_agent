package com.enterprise.agent;

import com.enterprise.agent.common.constant.PlatformConstants;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 轻量级单元测试（不依赖 Docker）。
 */
class AgentPlatformSmokeTest {

    @Test
    void platformConstantsShouldBeDefined() {
        assertEquals("agent-platform", PlatformConstants.APPLICATION_NAME);
        assertEquals("/api/v1", PlatformConstants.API_V1_PREFIX);
    }
}
