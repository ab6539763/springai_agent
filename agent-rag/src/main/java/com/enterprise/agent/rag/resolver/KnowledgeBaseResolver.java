package com.enterprise.agent.rag.resolver;

/**
 * 知识库编码解析器，由 admin 模块提供数据库实现。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
public interface KnowledgeBaseResolver {

    Long resolveKbId(String kbCode);
}
