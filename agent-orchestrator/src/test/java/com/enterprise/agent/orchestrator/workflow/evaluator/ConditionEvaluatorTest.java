package com.enterprise.agent.orchestrator.workflow.evaluator;

import com.enterprise.agent.orchestrator.workflow.model.ConditionOperator;
import com.enterprise.agent.orchestrator.workflow.model.StepResult;
import com.enterprise.agent.orchestrator.workflow.model.WorkflowContext;
import com.enterprise.agent.orchestrator.workflow.model.WorkflowNode;
import com.enterprise.agent.orchestrator.workflow.template.MessageTemplateResolver;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConditionEvaluatorTest {

    private final ConditionEvaluator evaluator = new ConditionEvaluator(new MessageTemplateResolver());

    @Test
    void shouldEvaluateContainsCondition() {
        WorkflowContext context = new WorkflowContext();
        context.putStep("classify", StepResult.builder().output("需要计算").success(true).build());

        WorkflowNode node = new WorkflowNode();
        node.setSource("steps.classify.output");
        node.setOperator(ConditionOperator.CONTAINS);
        node.setValue("需要计算");

        assertTrue(evaluator.evaluate(node, context));

        node.setValue("不需要");
        assertFalse(evaluator.evaluate(node, context));
    }
}
