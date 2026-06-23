package com.enterprise.agent.rag.embedding;

import java.util.List;

/**
 * 文本向量化服务接口。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
public interface EmbeddingService {

    float[] embed(String text);

    List<float[]> embedBatch(List<String> texts);
}
