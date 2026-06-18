package com.enterprise.agent.core.memory;

import org.springframework.ai.chat.messages.Message;

import java.util.List;

/**
 * 会话短期记忆接口。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
public interface ConversationMemory {

    List<Message> load(String sessionId);

    void save(String sessionId, List<Message> messages);

    void append(String sessionId, Message message);

    void clear(String sessionId);
}
