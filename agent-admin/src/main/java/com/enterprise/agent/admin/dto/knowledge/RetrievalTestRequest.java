package com.enterprise.agent.admin.dto.knowledge;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 检索测试请求。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Data
public class RetrievalTestRequest {

    @NotBlank(message = "查询内容不能为空")
    private String query;

    @NotNull(message = "topK 不能为空")
    private Integer topK = 5;
}
