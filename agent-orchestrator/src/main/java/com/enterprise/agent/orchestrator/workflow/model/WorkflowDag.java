package com.enterprise.agent.orchestrator.workflow.model;

import lombok.Data;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 工作流 DAG 定义。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Data
public class WorkflowDag {

    private int version = 1;

    /** 入口节点 ID */
    private String entry;

    private Map<String, WorkflowNode> nodes = new LinkedHashMap<>();
}
