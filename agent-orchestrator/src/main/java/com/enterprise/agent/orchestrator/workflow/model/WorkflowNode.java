package com.enterprise.agent.orchestrator.workflow.model;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 工作流 DAG 节点定义。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Data
public class WorkflowNode {

    private WorkflowNodeType type;

    /** AGENT 节点：Agent 编码 */
    private String agentCode;

    /** AGENT 节点：消息模板，支持 {{input.xxx}} / {{steps.nodeId.output}} */
    private String messageTemplate;

    /** 串行下一节点 */
    private String next;

    /** PARALLEL 节点：并行分支子节点 ID 列表 */
    private List<String> branches = new ArrayList<>();

    /** CONDITION 节点：判断来源，如 steps.classifier.output */
    private String source;

    private ConditionOperator operator;

    private String value;

    /** CONDITION 节点：条件成立时的下一节点 */
    private String trueNext;

    /** CONDITION 节点：条件不成立时的下一节点 */
    private String falseNext;
}
