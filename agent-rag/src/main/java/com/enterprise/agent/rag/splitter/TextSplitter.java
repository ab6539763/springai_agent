package com.enterprise.agent.rag.splitter;

import com.enterprise.agent.rag.model.SplitConfig;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 可配置文本切分器（按字符窗口滑动切分）。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Component
public class TextSplitter {

    public List<String> split(String text, SplitConfig config) {
        if (!StringUtils.hasText(text)) {
            return List.of();
        }
        String normalized = text.replace("\r\n", "\n").trim();
        int chunkSize = Math.max(config.getChunkSize(), 100);
        int overlap = Math.min(config.getChunkOverlap(), chunkSize / 2);
        int step = chunkSize - overlap;

        List<String> chunks = new ArrayList<>();
        for (int start = 0; start < normalized.length(); start += step) {
            int end = Math.min(start + chunkSize, normalized.length());
            String chunk = normalized.substring(start, end).trim();
            if (!chunk.isEmpty()) {
                chunks.add(chunk);
            }
            if (end >= normalized.length()) {
                break;
            }
        }
        return chunks;
    }
}
