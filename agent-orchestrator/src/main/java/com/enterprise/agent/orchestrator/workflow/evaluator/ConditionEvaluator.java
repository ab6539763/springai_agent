package com.enterprise.agent.orchestrator.workflow.evaluator;

import com.enterprise.agent.orchestrator.workflow.model.ConditionOperator;
import com.enterprise.agent.orchestrator.workflow.model.WorkflowContext;
import com.enterprise.agent.orchestrator.workflow.model.WorkflowNode;
import com.enterprise.agent.orchestrator.workflow.template.MessageTemplateResolver;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * 条件分支求值器。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Component
@RequiredArgsConstructor
public class ConditionEvaluator {

    private final MessageTemplateResolver templateResolver;

    public boolean evaluate(WorkflowNode node, WorkflowContext context) {
        String actual = templateResolver.resolveSource(node.getSource(), context);
        String expected = node.getValue() == null ? "" : node.getValue();
        return switch (node.getOperator()) {
            case CONTAINS -> actual.contains(expected);
            case NOT_CONTAINS -> !actual.contains(expected);
            case EQUALS -> actual.equals(expected);
            case NOT_EMPTY -> StringUtils.hasText(actual);
        };
    }
}
