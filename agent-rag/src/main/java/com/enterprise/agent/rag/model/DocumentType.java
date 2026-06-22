package com.enterprise.agent.rag.model;

/**
 * 支持的文档类型。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
public enum DocumentType {

    PDF("pdf"),
    WORD("docx"),
    MARKDOWN("md"),
    TEXT("txt"),
    HTML("html"),
    WEB("web");

    private final String extension;

    DocumentType(String extension) {
        this.extension = extension;
    }

    public String getExtension() {
        return extension;
    }

    public static DocumentType fromFileName(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return TEXT;
        }
        String ext = fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase();
        return switch (ext) {
            case "pdf" -> PDF;
            case "doc", "docx" -> WORD;
            case "md", "markdown" -> MARKDOWN;
            case "txt" -> TEXT;
            case "html", "htm" -> HTML;
            default -> TEXT;
        };
    }
}
