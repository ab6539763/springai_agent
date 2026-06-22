package com.enterprise.agent.admin.dto.knowledge;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 创建知识库请求。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Data
public class KnowledgeBaseCreateRequest {

    @NotBlank(message = "知识库编码不能为空")
    @Size(max = 64, message = "知识库编码最长 64 字符")
    private String kbCode;

    @NotBlank(message = "知识库名称不能为空")
    @Size(max = 128, message = "知识库名称最长 128 字符")
    private String name;

    private String description;

    private Integer chunkSize;

    private Integer chunkOverlap;
}
