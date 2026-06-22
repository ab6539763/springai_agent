package com.enterprise.agent.rag.service;

import com.enterprise.agent.core.agent.RagBinding;
import com.enterprise.agent.core.rag.RagContextProvider;
import com.enterprise.agent.rag.model.RetrievalRequest;
import com.enterprise.agent.rag.resolver.KnowledgeBaseResolver;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * RAG 上下文增强器，供 Agent 引擎在推理前注入检索结果。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
public class RagContextEnricher implements RagContextProvider {

    private final KnowledgeRetrievalService retrievalService;
    private final KnowledgeBaseResolver knowledgeBaseResolver;

    @Override
    public String buildContext(RagBinding ragBinding, String userQuery) {
        if (ragBinding == null || !ragBinding.isEnabled() || !StringUtils.hasText(ragBinding.getKbCode())) {
            return "";
        }
        Long kbId = knowledgeBaseResolver.resolveKbId(ragBinding.getKbCode());
        return retrievalService.buildContext(RetrievalRequest.builder()
                .kbId(kbId)
                .query(userQuery)
                .topK(ragBinding.getTopK())
                .scoreThreshold(ragBinding.getScoreThreshold())
                .build());
    }
}
