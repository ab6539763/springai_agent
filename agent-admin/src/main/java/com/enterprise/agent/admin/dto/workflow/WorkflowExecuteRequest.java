package com.enterprise.agent.admin.dto.workflow;

import lombok.Data;

import java.util.Map;

@Data
public class WorkflowExecuteRequest {

    private Map<String, Object> input;

    /** 是否异步执行（需启用 RabbitMQ） */
    private boolean async = false;
}
