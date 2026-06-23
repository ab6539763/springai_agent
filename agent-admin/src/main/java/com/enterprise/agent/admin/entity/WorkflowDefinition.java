package com.enterprise.agent.admin.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 工作流定义实体。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("workflow_definition")
public class WorkflowDefinition extends BaseEntity {

    private String workflowCode;
    private String name;
    private String description;
    private String dagDefinition;
    private String status;
    private Integer version;
    private Long createdBy;
}
