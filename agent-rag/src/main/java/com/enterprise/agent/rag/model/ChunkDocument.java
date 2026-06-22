package com.enterprise.agent.rag.model;

import lombok.Builder;
import lombok.Data;

import java.util.Map;

/**
 * 待入库的文档切片。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Data
@Builder
public class ChunkDocument {

    private int chunkIndex;
    private String content;
    private int tokenCount;
    private float[] embedding;
    private Map<String, Object> metadata;
}
