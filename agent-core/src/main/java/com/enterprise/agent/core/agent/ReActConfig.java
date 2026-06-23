package com.enterprise.agent.core.agent;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * ReAct 推理配置。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Data
public class ReActConfig {

    /** 最大推理轮次 */
    private int maxRounds = 10;

    /** 超时时间（秒） */
    private int timeoutSeconds = 120;
}
