package com.enterprise.agent.rag.tool;

import com.enterprise.agent.core.agent.RagBinding;
import com.enterprise.agent.core.tool.AgentTool;
import com.enterprise.agent.core.tool.ToolExecutionContext;
import com.enterprise.agent.core.tool.ToolResult;
import com.enterprise.agent.rag.model.RetrievalRequest;
import com.enterprise.agent.rag.model.RetrievalResult;
import com.enterprise.agent.rag.model.RetrievedChunk;
import com.enterprise.agent.rag.resolver.KnowledgeBaseResolver;
import com.enterprise.agent.rag.service.KnowledgeRetrievalService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Map;

/**
 * 知识库检索工具，支持 Agent 在对话中主动检索知识库。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Component
@RequiredArgsConstructor
public class KnowledgeSearchTool implements AgentTool {

    private final KnowledgeRetrievalService retrievalService;
    private final KnowledgeBaseResolver knowledgeBaseResolver;

    @Override
    public String getCode() {
        return "knowledge_search";
    }

    @Override
    public String getName() {
        return "知识库检索";
    }

    @Override
    public String getDescription() {
        return "从企业知识库检索相关信息，参数 query(必填)、kb_code(可选，默认使用 Agent 绑定的知识库)";
    }

    @Override
    public ToolResult execute(ToolExecutionContext context, Map<String, Object> arguments) {
        long start = System.currentTimeMillis();
        Object queryObj = arguments.get("query");
        if (queryObj == null || !StringUtils.hasText(queryObj.toString())) {
            return ToolResult.failure("缺少参数 query", System.currentTimeMillis() - start);
        }
        String query = queryObj.toString();

        String kbCode = resolveKbCode(context, arguments);
        if (!StringUtils.hasText(kbCode)) {
            return ToolResult.failure("未指定知识库，请在参数 kb_code 中提供或绑定 Agent 知识库", System.currentTimeMillis() - start);
        }

        Long kbId = knowledgeBaseResolver.resolveKbId(kbCode);
        RagBinding ragBinding = context.getRagBinding();
        int topK = ragBinding != null ? ragBinding.getTopK() : 5;
        double scoreThreshold = ragBinding != null ? ragBinding.getScoreThreshold() : 0.0;

        RetrievalResult result = retrievalService.retrieve(RetrievalRequest.builder()
                .kbId(kbId)
                .query(query)
                .topK(topK)
                .scoreThreshold(scoreThreshold)
                .build());

        if (result.getChunks().isEmpty()) {
            return ToolResult.success("未检索到相关知识库内容", System.currentTimeMillis() - start);
        }

        StringBuilder sb = new StringBuilder("知识库检索结果：\n");
        int index = 1;
        for (RetrievedChunk chunk : result.getChunks()) {
            sb.append(index++).append(". [")
                    .append(chunk.getFileName() == null ? "unknown" : chunk.getFileName())
                    .append("] score=")
                    .append(String.format("%.4f", chunk.getScore()))
                    .append("\n")
                    .append(chunk.getContent())
                    .append("\n\n");
        }
        return ToolResult.success(sb.toString().trim(), System.currentTimeMillis() - start);
    }

    private String resolveKbCode(ToolExecutionContext context, Map<String, Object> arguments) {
        Object kbCodeArg = arguments.get("kb_code");
        if (kbCodeArg != null && StringUtils.hasText(kbCodeArg.toString())) {
            return kbCodeArg.toString();
        }
        RagBinding ragBinding = context.getRagBinding();
        if (ragBinding != null && StringUtils.hasText(ragBinding.getKbCode())) {
            return ragBinding.getKbCode();
        }
        return null;
    }
}
