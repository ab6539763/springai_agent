package com.enterprise.agent.rag.service;

import com.enterprise.agent.rag.config.RagProperties;
import com.enterprise.agent.rag.embedding.EmbeddingService;
import com.enterprise.agent.rag.model.RetrievalRequest;
import com.enterprise.agent.rag.model.RetrievalResult;
import com.enterprise.agent.rag.model.RetrievedChunk;
import com.enterprise.agent.rag.retriever.RrfReranker;
import com.enterprise.agent.rag.store.KnowledgeChunkRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 知识库检索服务：混合检索 + RRF 重排。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class KnowledgeRetrievalService {

    private final EmbeddingService embeddingService;
    private final KnowledgeChunkRepository chunkRepository;
    private final RrfReranker rrfReranker;
    private final RagProperties ragProperties;

    public RetrievalResult retrieve(RetrievalRequest request) {
        long start = System.currentTimeMillis();
        int candidateLimit = Math.max(request.getTopK() * 4, 20);

        float[] queryVector = embeddingService.embed(request.getQuery());
        List<RetrievedChunk> vectorResults = chunkRepository.vectorSearch(
                request.getKbId(), queryVector, candidateLimit);
        List<RetrievedChunk> keywordResults = chunkRepository.keywordSearch(
                request.getKbId(), request.getQuery(), candidateLimit);

        List<RetrievedChunk> fused = rrfReranker.fuse(
                vectorResults,
                keywordResults,
                ragProperties.getRrfK(),
                request.getTopK());

        if (request.getScoreThreshold() > 0) {
            fused = fused.stream()
                    .filter(chunk -> chunk.getScore() >= request.getScoreThreshold())
                    .toList();
        }

        return RetrievalResult.builder()
                .query(request.getQuery())
                .kbId(request.getKbId())
                .chunks(fused)
                .durationMs(System.currentTimeMillis() - start)
                .build();
    }

    public String buildContext(RetrievalRequest request) {
        RetrievalResult result = retrieve(request);
        if (result.getChunks().isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder("以下是与问题相关的知识库片段：\n");
        int index = 1;
        for (RetrievedChunk chunk : result.getChunks()) {
            sb.append(index++).append(". [")
                    .append(chunk.getFileName() == null ? "unknown" : chunk.getFileName())
                    .append("] ")
                    .append(chunk.getContent())
                    .append("\n\n");
        }
        return sb.toString().trim();
    }
}
