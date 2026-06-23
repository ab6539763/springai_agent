package com.enterprise.agent.rag.retriever;

import com.enterprise.agent.rag.model.RetrievedChunk;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * RRF（Reciprocal Rank Fusion）重排序器，融合向量与关键词检索结果。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Component
public class RrfReranker {

    public List<RetrievedChunk> fuse(List<RetrievedChunk> vectorResults,
                                    List<RetrievedChunk> keywordResults,
                                    int rrfK,
                                    int topK) {
        Map<Long, Double> scoreMap = new HashMap<>();
        Map<Long, RetrievedChunk> chunkMap = new HashMap<>();

        applyRank(scoreMap, chunkMap, vectorResults, rrfK);
        applyRank(scoreMap, chunkMap, keywordResults, rrfK);

        List<RetrievedChunk> fused = new ArrayList<>();
        scoreMap.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue(Comparator.reverseOrder()))
                .limit(topK)
                .forEach(entry -> {
                    RetrievedChunk chunk = chunkMap.get(entry.getKey());
                    chunk.setScore(entry.getValue());
                    fused.add(chunk);
                });
        return fused;
    }

    private void applyRank(Map<Long, Double> scoreMap,
                           Map<Long, RetrievedChunk> chunkMap,
                           List<RetrievedChunk> results,
                           int rrfK) {
        for (int i = 0; i < results.size(); i++) {
            RetrievedChunk chunk = results.get(i);
            double rrf = 1.0 / (rrfK + i + 1);
            scoreMap.merge(chunk.getChunkId(), rrf, Double::sum);
            chunkMap.putIfAbsent(chunk.getChunkId(), chunk);
        }
    }
}
