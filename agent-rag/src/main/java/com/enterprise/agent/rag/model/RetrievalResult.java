package com.enterprise.agent.rag.model;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * 检索结果。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Data
@Builder
public class RetrievalResult {

    private String query;
    private Long kbId;
    private List<RetrievedChunk> chunks;
    private long durationMs;
}
