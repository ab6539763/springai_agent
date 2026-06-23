package com.enterprise.agent.rag.retriever;

import com.enterprise.agent.rag.model.RetrievedChunk;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RrfRerankerTest {

    private final RrfReranker reranker = new RrfReranker();

    @Test
    void shouldFuseVectorAndKeywordResults() {
        List<RetrievedChunk> vectorResults = List.of(
                RetrievedChunk.builder().chunkId(1L).content("vector-1").score(0.9).build(),
                RetrievedChunk.builder().chunkId(2L).content("vector-2").score(0.8).build());
        List<RetrievedChunk> keywordResults = List.of(
                RetrievedChunk.builder().chunkId(2L).content("keyword-2").score(0.7).build(),
                RetrievedChunk.builder().chunkId(3L).content("keyword-3").score(0.6).build());

        List<RetrievedChunk> fused = reranker.fuse(vectorResults, keywordResults, 60, 2);

        assertEquals(2, fused.size());
        assertEquals(2L, fused.getFirst().getChunkId());
        assertTrue(fused.getFirst().getScore() > 0);
    }
}
