package com.enterprise.agent.admin.rag;

import com.enterprise.agent.admin.service.KnowledgeBaseService;
import com.enterprise.agent.rag.resolver.KnowledgeBaseResolver;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 基于数据库的知识库编码解析实现。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Component
@RequiredArgsConstructor
public class DbKnowledgeBaseResolver implements KnowledgeBaseResolver {

    private final KnowledgeBaseService knowledgeBaseService;

    @Override
    public Long resolveKbId(String kbCode) {
        return knowledgeBaseService.getRequiredByCode(kbCode).getId();
    }
}
