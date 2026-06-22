package com.enterprise.agent.rag.service;

import com.enterprise.agent.rag.config.RagProperties;
import com.enterprise.agent.rag.embedding.EmbeddingService;
import com.enterprise.agent.rag.loader.CompositeDocumentLoader;
import com.enterprise.agent.rag.model.ChunkDocument;
import com.enterprise.agent.rag.model.DocumentType;
import com.enterprise.agent.rag.model.SplitConfig;
import com.enterprise.agent.rag.splitter.TextSplitter;
import com.enterprise.agent.rag.store.KnowledgeChunkRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 文档向量化入库服务。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentVectorizationService {

    private final CompositeDocumentLoader documentLoader;
    private final TextSplitter textSplitter;
    private final EmbeddingService embeddingService;
    private final KnowledgeChunkRepository chunkRepository;
    private final ObjectMapper objectMapper;

    public List<ChunkDocument> vectorize(Path filePath,
                                         DocumentType type,
                                         SplitConfig splitConfig,
                                         Long kbId,
                                         Long documentId,
                                         String fileName) throws Exception {
        chunkRepository.deleteByDocumentId(documentId);

        String content = documentLoader.load(filePath, type);
        List<String> textChunks = textSplitter.split(content, splitConfig);
        List<float[]> embeddings = embeddingService.embedBatch(textChunks);

        List<ChunkDocument> result = new ArrayList<>();
        for (int i = 0; i < textChunks.size(); i++) {
            String chunkText = textChunks.get(i);
            ChunkDocument chunk = ChunkDocument.builder()
                    .chunkIndex(i)
                    .content(chunkText)
                    .tokenCount(estimateTokens(chunkText))
                    .embedding(embeddings.get(i))
                    .metadata(Map.of("fileName", fileName))
                    .build();

            Map<String, Object> meta = new HashMap<>();
            meta.put("fileName", fileName);
            meta.put("chunkIndex", i);
            String metadataJson = objectMapper.writeValueAsString(meta);

            chunkRepository.insertChunk(kbId, documentId, chunk, metadataJson);
            result.add(chunk);
        }
        log.info("Vectorized document {} into {} chunks", fileName, result.size());
        return result;
    }

    private int estimateTokens(String text) {
        return Math.max(1, text.length() / 4);
    }
}
