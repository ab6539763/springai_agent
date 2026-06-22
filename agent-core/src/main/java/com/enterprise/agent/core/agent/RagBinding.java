package com.enterprise.agent.core.agent;

import lombok.Data;

/**
 * Agent 与知识库的 RAG 绑定配置。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Data
public class RagBinding {

    /** 是否启用 RAG */
    private boolean enabled = true;

    /** 绑定的知识库编码 */
    private String kbCode;

    /** 检索返回条数 */
    private int topK = 5;

    /** 相关性分数阈值（0 表示不过滤） */
    private double scoreThreshold = 0.0;

    /** 是否在推理前自动注入检索上下文 */
    private boolean injectContext = true;
}
