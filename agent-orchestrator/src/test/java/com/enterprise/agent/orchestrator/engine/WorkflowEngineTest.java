package com.enterprise.agent.orchestrator.engine;

import com.enterprise.agent.core.service.AgentExecutionResult;
import com.enterprise.agent.orchestrator.workflow.evaluator.ConditionEvaluator;
import com.enterprise.agent.orchestrator.workflow.model.WorkflowDag;
import com.enterprise.agent.orchestrator.workflow.model.WorkflowExecutionResult;
import com.enterprise.agent.orchestrator.workflow.model.WorkflowNode;
import com.enterprise.agent.orchestrator.workflow.model.WorkflowNodeType;
import com.enterprise.agent.orchestrator.workflow.parser.WorkflowDagParser;
import com.enterprise.agent.orchestrator.workflow.template.MessageTemplateResolver;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WorkflowEngineTest {

    private WorkflowEngine workflowEngine;

    @BeforeEach
    void setUp() {
        WorkflowAgentExecutor agentExecutor = (agentCode, message, userId, sessionId) -> {
            if (message.contains("判断")) {
                return AgentExecutionResult.builder().answer("需要计算").build();
            }
            return AgentExecutionResult.builder().answer("答案是 5").build();
        };
        workflowEngine = new WorkflowEngine(
                agentExecutor,
                new MessageTemplateResolver(),
                new ConditionEvaluator(new MessageTemplateResolver()));
    }

    @Test
    void shouldExecuteConditionBranchWorkflow() {
        String json = """
                {
                  "version": 1,
                  "entry": "classify",
                  "nodes": {
                    "classify": {
                      "type": "AGENT",
                      "agentCode": "default-assistant",
                      "messageTemplate": "请判断：{{input.question}}",
                      "next": "route"
                    },
                    "route": {
                      "type": "CONDITION",
                      "source": "steps.classify.output",
                      "operator": "CONTAINS",
                      "value": "需要计算",
                      "trueNext": "calculate",
                      "falseNext": "answer"
                    },
                    "calculate": {
                      "type": "AGENT",
                      "agentCode": "default-assistant",
                      "messageTemplate": "计算 {{input.question}}",
                      "next": "end"
                    },
                    "answer": {
                      "type": "AGENT",
                      "agentCode": "default-assistant",
                      "messageTemplate": "回答 {{input.question}}",
                      "next": "end"
                    },
                    "end": { "type": "END" }
                  }
                }
                """;
        WorkflowDag dag = new WorkflowDagParser(new ObjectMapper()).parse(json);
        WorkflowExecutionResult result = workflowEngine.execute(
                dag, "test-flow", Map.of("question", "2+3"), 1L);

        assertEquals("COMPLETED", result.getStatus());
        assertEquals("答案是 5", result.getFinalOutput());
        assertTrue(result.getSteps().size() >= 3);
    }
}
