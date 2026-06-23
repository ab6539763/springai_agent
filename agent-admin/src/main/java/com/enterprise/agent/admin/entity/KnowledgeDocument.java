package com.enterprise.agent.admin.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 知识库文档实体。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("knowledge_document")
public class KnowledgeDocument extends BaseEntity {

    private Long kbId;
    private String fileName;
    private String fileType;
    private Long fileSize;
    private String storagePath;
    private String contentHash;
    private String vectorizeStatus;
    private Integer chunkCount;
    private String errorMessage;
    private Long createdBy;
}
