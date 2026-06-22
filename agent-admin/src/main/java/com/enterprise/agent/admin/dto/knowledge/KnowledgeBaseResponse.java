package com.enterprise.agent.admin.dto.knowledge;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 知识库响应 DTO。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Data
@Builder
public class KnowledgeBaseResponse {

    private Long id;
    private String kbCode;
    private String name;
    private String description;
    private String embeddingModel;
    private Integer embeddingDimension;
    private Integer chunkSize;
    private Integer chunkOverlap;
    private String status;
    private Integer documentCount;
    private Integer chunkCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
