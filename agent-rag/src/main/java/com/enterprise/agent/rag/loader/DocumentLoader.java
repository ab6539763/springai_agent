package com.enterprise.agent.rag.loader;

import com.enterprise.agent.rag.model.DocumentType;

import java.io.InputStream;
import java.nio.file.Path;

/**
 * 文档加载器接口。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
public interface DocumentLoader {

    boolean supports(DocumentType type);

    String load(Path filePath, DocumentType type);

    String loadFromUrl(String url);
}
