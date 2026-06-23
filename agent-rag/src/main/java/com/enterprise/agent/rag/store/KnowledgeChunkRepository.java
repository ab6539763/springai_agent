package com.enterprise.agent.rag.store;

import com.enterprise.agent.rag.model.ChunkDocument;
import com.enterprise.agent.rag.model.RetrievedChunk;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * 知识库切片 pgvector 存储与检索。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Repository
@RequiredArgsConstructor
public class KnowledgeChunkRepository {

    private final JdbcTemplate jdbcTemplate;

    public void insertChunk(Long kbId,
                            Long documentId,
                            ChunkDocument chunk,
                            String metadataJson) {
        String sql = """
                INSERT INTO knowledge_chunk
                    (kb_id, document_id, chunk_index, content, token_count, embedding, content_tsv, metadata)
                VALUES (?, ?, ?, ?, ?, ?::vector, to_tsvector('simple', ?), ?::jsonb)
                """;
        jdbcTemplate.update(sql,
                kbId,
                documentId,
                chunk.getChunkIndex(),
                chunk.getContent(),
                chunk.getTokenCount(),
                toPgVector(chunk.getEmbedding()),
                chunk.getContent(),
                metadataJson);
    }

    public void deleteByDocumentId(Long documentId) {
        jdbcTemplate.update("DELETE FROM knowledge_chunk WHERE document_id = ?", documentId);
    }

    public List<RetrievedChunk> vectorSearch(Long kbId, float[] queryVector, int limit) {
        String sql = """
                SELECT c.id, c.kb_id, c.document_id, c.chunk_index, c.content,
                       1 - (c.embedding <=> ?::vector) AS score,
                       d.file_name
                FROM knowledge_chunk c
                LEFT JOIN knowledge_document d ON c.document_id = d.id
                WHERE c.kb_id = ?
                ORDER BY c.embedding <=> ?::vector
                LIMIT ?
                """;
        String vector = toPgVector(queryVector);
        return jdbcTemplate.query(sql, chunkRowMapper(), vector, kbId, vector, limit);
    }

    public List<RetrievedChunk> keywordSearch(Long kbId, String keyword, int limit) {
        String sql = """
                SELECT c.id, c.kb_id, c.document_id, c.chunk_index, c.content,
                       ts_rank(c.content_tsv, plainto_tsquery('simple', ?)) AS score,
                       d.file_name
                FROM knowledge_chunk c
                LEFT JOIN knowledge_document d ON c.document_id = d.id
                WHERE c.kb_id = ?
                  AND c.content_tsv @@ plainto_tsquery('simple', ?)
                ORDER BY score DESC
                LIMIT ?
                """;
        return jdbcTemplate.query(sql, chunkRowMapper(), keyword, kbId, keyword, limit);
    }

    public List<RetrievedChunk> listByDocumentId(Long documentId) {
        String sql = """
                SELECT c.id, c.kb_id, c.document_id, c.chunk_index, c.content,
                       0 AS score, d.file_name
                FROM knowledge_chunk c
                LEFT JOIN knowledge_document d ON c.document_id = d.id
                WHERE c.document_id = ?
                ORDER BY c.chunk_index
                """;
        return jdbcTemplate.query(sql, chunkRowMapper(), documentId);
    }

    public int countByKbId(Long kbId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM knowledge_chunk WHERE kb_id = ?", Integer.class, kbId);
        return count == null ? 0 : count;
    }

    private RowMapper<RetrievedChunk> chunkRowMapper() {
        return (rs, rowNum) -> RetrievedChunk.builder()
                .chunkId(rs.getLong("id"))
                .kbId(rs.getLong("kb_id"))
                .documentId(rs.getLong("document_id"))
                .chunkIndex(rs.getInt("chunk_index"))
                .content(rs.getString("content"))
                .score(rs.getDouble("score"))
                .fileName(rs.getString("file_name"))
                .build();
    }

    private String toPgVector(float[] vector) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < vector.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(vector[i]);
        }
        sb.append(']');
        return sb.toString();
    }
}
