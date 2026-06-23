package com.enterprise.agent.orchestrator.workflow.parser;

import com.enterprise.agent.common.exception.BizException;
import com.enterprise.agent.orchestrator.workflow.model.WorkflowDag;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WorkflowDagParserTest {

    private WorkflowDagParser parser;

    @BeforeEach
    void setUp() {
        parser = new WorkflowDagParser(new ObjectMapper());
    }

    @Test
    void shouldParseValidDag() {
        String json = """
                {
                  "version": 1,
                  "entry": "start",
                  "nodes": {
                    "start": {
                      "type": "AGENT",
                      "agentCode": "default-assistant",
                      "messageTemplate": "{{input.question}}",
                      "next": "end"
                    },
                    "end": { "type": "END" }
                  }
                }
                """;
        WorkflowDag dag = parser.parse(json);
        assertEquals("start", dag.getEntry());
        assertEquals(2, dag.getNodes().size());
    }

    @Test
    void shouldRejectMissingEntry() {
        String json = """
                {
                  "version": 1,
                  "nodes": {
                    "end": { "type": "END" }
                  }
                }
                """;
        assertThrows(BizException.class, () -> parser.parse(json));
    }
}
