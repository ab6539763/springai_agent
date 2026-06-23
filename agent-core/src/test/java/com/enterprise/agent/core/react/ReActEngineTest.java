package com.enterprise.agent.core.react;

import com.enterprise.agent.core.agent.AgentDefinition;
import com.enterprise.agent.core.agent.AgentRegistry;
import com.enterprise.agent.core.agent.ReActConfig;
import com.enterprise.agent.core.memory.ConversationMemory;
import com.enterprise.agent.core.service.AgentExecutionRequest;
import com.enterprise.agent.core.service.AgentExecutionResult;
import com.enterprise.agent.core.tool.ToolRegistry;
import com.enterprise.agent.core.tool.builtin.CalculatorTool;
import com.enterprise.agent.core.tool.builtin.WebSearchTool;
import com.enterprise.agent.llm.config.LlmProperties;
import com.enterprise.agent.llm.model.LlmModelConfig;
import com.enterprise.agent.llm.model.LlmProviderType;
import com.enterprise.agent.llm.provider.ChatModelFactory;
import com.enterprise.agent.llm.router.LlmModelRegistry;
import com.enterprise.agent.llm.router.LlmRouter;
import com.enterprise.agent.llm.service.LlmService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.ai.chat.messages.Message;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReActEngineTest {

    @Mock
    private AgentRegistry agentRegistry;

    @Mock
    private ConversationMemory conversationMemory;

    @Mock
    private ObjectProvider<com.enterprise.agent.core.rag.RagContextProvider> ragContextProvider;

    private ReActEngine reActEngine;

    @BeforeEach
    void setUp() {
        ObjectMapper objectMapper = new ObjectMapper();
        ToolRegistry toolRegistry = new ToolRegistry(
                List.of(new CalculatorTool(), new WebSearchTool()), objectMapper);

        LlmProperties props = new LlmProperties();
        LlmModelConfig config = new LlmModelConfig();
        config.setProvider(LlmProviderType.MOCK);
        config.setModelName("mock-v1");
        config.setEnabled(true);
        props.setDefaultModel("mock-assistant");
        props.getModels().put("mock-assistant", config);

        LlmModelRegistry registry = new LlmModelRegistry(props, new ChatModelFactory());
        registry.init();
        LlmService llmService = new LlmService(new LlmRouter(registry));

        reActEngine = new ReActEngine(agentRegistry, toolRegistry, llmService, conversationMemory, ragContextProvider);
    }

    @Test
    void shouldExecuteCalculatorToolFlow() {
        AgentDefinition agent = new AgentDefinition();
        agent.setAgentCode("default-assistant");
        agent.setSystemPrompt("你是助手");
        agent.setModelRef("mock-assistant");
        agent.setTools(List.of("calculator"));
        agent.setReact(new ReActConfig());
        when(agentRegistry.getRequired(anyString())).thenReturn(agent);
        when(conversationMemory.load(anyString())).thenReturn(List.<Message>of());

        AgentExecutionResult result = reActEngine.execute(AgentExecutionRequest.builder()
                .agentCode("default-assistant")
                .message("请计算 2+3")
                .build());

        assertNotNull(result.getAnswer());
        assertTrue(result.getRounds() >= 1);
    }
}
