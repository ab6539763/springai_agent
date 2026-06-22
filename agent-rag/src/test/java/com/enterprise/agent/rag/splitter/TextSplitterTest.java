package com.enterprise.agent.rag.splitter;

import com.enterprise.agent.rag.model.SplitConfig;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TextSplitterTest {

    private final TextSplitter textSplitter = new TextSplitter();

    @Test
    void shouldSplitWithOverlap() {
        SplitConfig config = new SplitConfig();
        config.setChunkSize(100);
        config.setChunkOverlap(20);

        String text = "A".repeat(250);
        List<String> chunks = textSplitter.split(text, config);

        assertTrue(chunks.size() >= 2);
        assertEquals(100, chunks.getFirst().length());
    }

    @Test
    void shouldReturnEmptyForBlankText() {
        assertTrue(textSplitter.split("  ", new SplitConfig()).isEmpty());
    }
}
