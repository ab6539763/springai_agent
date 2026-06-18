package com.enterprise.agent.llm.provider;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;

import static org.junit.jupiter.api.Assertions.assertTrue;

class MockChatModelTest {

  @Test
  void shouldReturnMockResponse() {
    MockChatModel model = new MockChatModel("mock-v1");
    ChatResponse response = model.call(new Prompt(new UserMessage("你好")));
    assertTrue(response.getResult().getOutput().getText().contains("你好"));
  }
}
