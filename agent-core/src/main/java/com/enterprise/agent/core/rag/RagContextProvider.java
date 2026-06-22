package com.enterprise.agent.core.rag;

import com.enterprise.agent.core.agent.RagBinding;

/**
 * RAG 上下文提供者，由 agent-rag 模块实现。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
public interface RagContextProvider {

    /**
     * 根据用户问题检索知识库并构建上下文。
     *
     * @return 检索上下文，无结果时返回空字符串
     */
    String buildContext(RagBinding ragBinding, String userQuery);
}
