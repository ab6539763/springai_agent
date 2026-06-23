package com.enterprise.agent.admin.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 知识库实体。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("knowledge_base")
public class KnowledgeBase extends BaseEntity {

    private String kbCode;
    private String name;
    private String description;
    private String embeddingModel;
    private Integer embeddingDimension;
    private String splitConfig;
    private String status;
    private Integer documentCount;
    private Integer chunkCount;
    private Long createdBy;
}
