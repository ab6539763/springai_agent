package com.enterprise.agent.rag.model;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * 检索请求。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Data
@Builder
public class RetrievalRequest {

    private Long kbId;
    private String query;
    private int topK;
    private double vectorWeight;
    private double keywordWeight;
    private double scoreThreshold;
}
