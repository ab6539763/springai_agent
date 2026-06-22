package com.enterprise.agent.rag.model;

import lombok.Builder;
import lombok.Data;

import java.util.Map;

/**
 * 检索到的文档切片。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Data
@Builder
public class RetrievedChunk {

    private Long chunkId;
    private Long documentId;
    private Long kbId;
    private int chunkIndex;
    private String content;
    private double score;
    private String fileName;
    private Map<String, Object> metadata;
}
