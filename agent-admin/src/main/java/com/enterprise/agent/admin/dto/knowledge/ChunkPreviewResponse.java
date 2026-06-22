package com.enterprise.agent.admin.dto.knowledge;

import com.enterprise.agent.rag.model.RetrievedChunk;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * 切片预览响应。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Data
@Builder
public class ChunkPreviewResponse {

    private Long documentId;
    private String fileName;
    private Integer totalChunks;
    private List<RetrievedChunk> chunks;
}
