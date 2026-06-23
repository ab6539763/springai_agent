package com.enterprise.agent.orchestrator.workflow.parser;

import com.enterprise.agent.common.enums.ErrorCode;
import com.enterprise.agent.common.exception.BizException;
import com.enterprise.agent.orchestrator.workflow.model.WorkflowDag;
import com.enterprise.agent.orchestrator.workflow.model.WorkflowNode;
import com.enterprise.agent.orchestrator.workflow.model.WorkflowNodeType;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Map;

/**
 * 工作流 DAG 解析与校验。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Component
@RequiredArgsConstructor
public class WorkflowDagParser {

    private final ObjectMapper objectMapper;

    public WorkflowDag parse(String dagJson) {
        try {
            WorkflowDag dag = objectMapper.readValue(dagJson, WorkflowDag.class);
            validate(dag);
            return dag;
        } catch (BizException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new BizException(ErrorCode.WORKFLOW_DAG_INVALID, ex.getMessage());
        }
    }

    public void validate(WorkflowDag dag) {
        if (dag == null || dag.getNodes() == null || dag.getNodes().isEmpty()) {
            throw new BizException(ErrorCode.WORKFLOW_DAG_INVALID, "DAG 节点不能为空");
        }
        if (!StringUtils.hasText(dag.getEntry())) {
            throw new BizException(ErrorCode.WORKFLOW_DAG_INVALID, "DAG 缺少 entry 入口节点");
        }
        if (!dag.getNodes().containsKey(dag.getEntry())) {
            throw new BizException(ErrorCode.WORKFLOW_DAG_INVALID, "入口节点不存在: " + dag.getEntry());
        }
        for (Map.Entry<String, WorkflowNode> entry : dag.getNodes().entrySet()) {
            validateNode(entry.getKey(), entry.getValue(), dag);
        }
    }

    private void validateNode(String nodeId, WorkflowNode node, WorkflowDag dag) {
        if (node == null || node.getType() == null) {
            throw new BizException(ErrorCode.WORKFLOW_DAG_INVALID, "节点类型缺失: " + nodeId);
        }
        switch (node.getType()) {
            case AGENT -> {
                if (!StringUtils.hasText(node.getAgentCode())) {
                    throw new BizException(ErrorCode.WORKFLOW_DAG_INVALID, "AGENT 节点缺少 agentCode: " + nodeId);
                }
                if (!StringUtils.hasText(node.getMessageTemplate())) {
                    throw new BizException(ErrorCode.WORKFLOW_DAG_INVALID, "AGENT 节点缺少 messageTemplate: " + nodeId);
                }
            }
            case PARALLEL -> {
                if (node.getBranches() == null || node.getBranches().isEmpty()) {
                    throw new BizException(ErrorCode.WORKFLOW_DAG_INVALID, "PARALLEL 节点缺少 branches: " + nodeId);
                }
                for (String branchId : node.getBranches()) {
                    if (!dag.getNodes().containsKey(branchId)) {
                        throw new BizException(ErrorCode.WORKFLOW_DAG_INVALID, "PARALLEL 分支节点不存在: " + branchId);
                    }
                }
            }
            case CONDITION -> {
                if (!StringUtils.hasText(node.getSource()) || node.getOperator() == null) {
                    throw new BizException(ErrorCode.WORKFLOW_DAG_INVALID, "CONDITION 节点配置不完整: " + nodeId);
                }
                if (!StringUtils.hasText(node.getTrueNext()) || !StringUtils.hasText(node.getFalseNext())) {
                    throw new BizException(ErrorCode.WORKFLOW_DAG_INVALID, "CONDITION 节点缺少分支: " + nodeId);
                }
            }
            case END -> {
                // no extra validation
            }
            default -> throw new BizException(ErrorCode.WORKFLOW_DAG_INVALID, "不支持的节点类型: " + node.getType());
        }
    }
}
