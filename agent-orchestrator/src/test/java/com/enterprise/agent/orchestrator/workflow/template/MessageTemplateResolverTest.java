package com.enterprise.agent.orchestrator.workflow.template;

import com.enterprise.agent.orchestrator.workflow.model.StepResult;
import com.enterprise.agent.orchestrator.workflow.model.WorkflowContext;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MessageTemplateResolverTest {

    private final MessageTemplateResolver resolver = new MessageTemplateResolver();

    @Test
    void shouldResolveInputAndStepVariables() {
        WorkflowContext context = new WorkflowContext();
        context.getInput().put("question", "1+1");
        context.putStep("classify", StepResult.builder()
                .nodeId("classify")
                .output("需要计算")
                .success(true)
                .build());

        String message = resolver.resolve(
                "问题: {{input.question}}; 判断: {{steps.classify.output}}", context);

        assertTrue(message.contains("1+1"));
        assertTrue(message.contains("需要计算"));
    }
}
