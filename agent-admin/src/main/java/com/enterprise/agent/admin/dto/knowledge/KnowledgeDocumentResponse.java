package com.enterprise.agent.admin.dto.knowledge;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 知识库文档响应 DTO。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Data
@Builder
public class KnowledgeDocumentResponse {

    private Long id;
    private Long kbId;
    private String fileName;
    private String fileType;
    private Long fileSize;
    private String vectorizeStatus;
    private Integer chunkCount;
    private String errorMessage;
    private LocalDateTime createdAt;
}
