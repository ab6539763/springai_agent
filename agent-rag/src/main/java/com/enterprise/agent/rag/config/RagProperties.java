package com.enterprise.agent.rag.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * RAG 模块配置。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Data
@Component
@ConfigurationProperties(prefix = "agent.rag")
public class RagProperties {

    /** 文档存储根目录 */
    private String storagePath = "./data/knowledge";

    /** 默认 Embedding 维度 */
    private int embeddingDimension = 1536;

    /** 默认 Embedding 模型 */
    private String defaultEmbeddingModel = "mock-embedding";

    /** 混合检索默认向量权重 */
    private double defaultVectorWeight = 0.7;

    /** 混合检索默认关键词权重 */
    private double defaultKeywordWeight = 0.3;

    /** RRF 融合常数 k */
    private int rrfK = 60;
}
