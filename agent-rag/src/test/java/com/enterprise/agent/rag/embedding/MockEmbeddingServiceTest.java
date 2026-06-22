package com.enterprise.agent.rag.embedding;

import com.enterprise.agent.rag.config.RagProperties;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class MockEmbeddingServiceTest {

    @Test
    void shouldGenerateDeterministicNormalizedVector() {
        RagProperties properties = new RagProperties();
        properties.setEmbeddingDimension(8);
        MockEmbeddingService service = new MockEmbeddingService(properties);

        float[] first = service.embed("hello");
        float[] second = service.embed("hello");
        float[] other = service.embed("world");

        assertEquals(8, first.length);
        assertEquals(first.length, second.length);
        for (int i = 0; i < first.length; i++) {
            assertEquals(first[i], second[i], 0.0001f);
        }
        assertNotEquals(first[0], other[0], 0.0001f);
    }
}
