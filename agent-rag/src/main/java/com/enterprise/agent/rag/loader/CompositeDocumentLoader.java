package com.enterprise.agent.rag.loader;

import com.enterprise.agent.common.enums.ErrorCode;
import com.enterprise.agent.common.exception.BizException;
import com.enterprise.agent.rag.model.DocumentType;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.ExtractedTextFormatter;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.core.io.FileSystemResource;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 多格式文档加载器：PDF / Word / Markdown / TXT / 网页。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Slf4j
@Component
public class CompositeDocumentLoader implements DocumentLoader {

    private final WebClient webClient = WebClient.builder()
            .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(4 * 1024 * 1024))
            .build();

    @Override
    public boolean supports(DocumentType type) {
        return true;
    }

    @Override
    public String load(Path filePath, DocumentType type) {
        try {
            return switch (type) {
                case PDF -> loadPdf(filePath);
                case WORD -> loadTika(filePath);
                case MARKDOWN, TEXT -> Files.readString(filePath, StandardCharsets.UTF_8);
                case HTML -> Jsoup.parse(filePath.toFile(), StandardCharsets.UTF_8.name()).text();
                case WEB -> throw new BizException(ErrorCode.BAD_REQUEST, "WEB 类型请使用 URL 加载");
            };
        } catch (BizException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("Failed to load document: {}", filePath, ex);
            throw new BizException(ErrorCode.INGESTION_FAILED, "文档解析失败: " + ex.getMessage());
        }
    }

    @Override
    public String loadFromUrl(String url) {
        try {
            String html = webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(20))
                    .block();
            if (html == null || html.isBlank()) {
                throw new BizException(ErrorCode.INGESTION_FAILED, "网页内容为空");
            }
            return Jsoup.parse(html).text();
        } catch (BizException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new BizException(ErrorCode.INGESTION_FAILED, "网页加载失败: " + ex.getMessage());
        }
    }

    private String loadPdf(Path filePath) {
        PagePdfDocumentReader reader = new PagePdfDocumentReader(
                new FileSystemResource(filePath.toFile()),
                PdfDocumentReaderConfig.builder()
                        .withPageExtractedTextFormatter(ExtractedTextFormatter.defaults())
                        .build());
        List<Document> documents = reader.get();
        return documents.stream().map(Document::getText).collect(Collectors.joining("\n\n"));
    }

    private String loadTika(Path filePath) {
        TikaDocumentReader reader = new TikaDocumentReader(new FileSystemResource(filePath.toFile()));
        return reader.get().stream().map(Document::getText).collect(Collectors.joining("\n\n"));
    }
}
