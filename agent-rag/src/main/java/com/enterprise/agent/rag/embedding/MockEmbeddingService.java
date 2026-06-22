package com.enterprise.agent.rag.embedding;

import com.enterprise.agent.rag.config.RagProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Mock Embedding 实现，基于文本哈希生成确定性向量，支持离线测试。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Component
@RequiredArgsConstructor
public class MockEmbeddingService implements EmbeddingService {

    private final RagProperties ragProperties;

    @Override
    public float[] embed(String text) {
        int dimension = ragProperties.getEmbeddingDimension();
        float[] vector = new float[dimension];
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        for (int i = 0; i < dimension; i++) {
            int idx = i % bytes.length;
            vector[i] = (bytes[idx] / 255.0f) - 0.5f;
        }
        normalize(vector);
        return vector;
    }

    @Override
    public List<float[]> embedBatch(List<String> texts) {
        List<float[]> vectors = new ArrayList<>(texts.size());
        for (String text : texts) {
            vectors.add(embed(text));
        }
        return vectors;
    }

    private void normalize(float[] vector) {
        double sum = 0;
        for (float v : vector) {
            sum += v * v;
        }
        double norm = Math.sqrt(sum);
        if (norm == 0) {
            return;
        }
        for (int i = 0; i < vector.length; i++) {
            vector[i] = (float) (vector[i] / norm);
        }
    }
}
