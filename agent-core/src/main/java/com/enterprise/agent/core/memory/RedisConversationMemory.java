package com.enterprise.agent.core.memory;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.ToolResponseMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 基于 Redis 的会话短期记忆。
 *
 * @author Enterprise Agent Platform
 * @since 1.0.0
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RedisConversationMemory implements ConversationMemory {

    private static final String KEY_PREFIX = "agent:memory:";
    private static final Duration TTL = Duration.ofHours(24);

    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;

    @Override
    public List<Message> load(String sessionId) {
        String json = stringRedisTemplate.opsForValue().get(KEY_PREFIX + sessionId);
        if (json == null || json.isBlank()) {
            return new ArrayList<>();
        }
        try {
            List<Map<String, Object>> raw = objectMapper.readValue(json, new TypeReference<>() {});
            List<Message> messages = new ArrayList<>();
            for (Map<String, Object> item : raw) {
                messages.add(deserializeMessage(item));
            }
            return messages;
        } catch (Exception ex) {
            log.warn("Failed to load memory for session {}", sessionId, ex);
            return new ArrayList<>();
        }
    }

    @Override
    public void save(String sessionId, List<Message> messages) {
        try {
            List<Map<String, Object>> raw = new ArrayList<>();
            for (Message message : messages) {
                raw.add(serializeMessage(message));
            }
            stringRedisTemplate.opsForValue().set(
                    KEY_PREFIX + sessionId,
                    objectMapper.writeValueAsString(raw),
                    TTL);
        } catch (Exception ex) {
            log.warn("Failed to save memory for session {}", sessionId, ex);
        }
    }

    @Override
    public void append(String sessionId, Message message) {
        List<Message> messages = load(sessionId);
        messages.add(message);
        save(sessionId, messages);
    }

    @Override
    public void clear(String sessionId) {
        stringRedisTemplate.delete(KEY_PREFIX + sessionId);
    }

    private Map<String, Object> serializeMessage(Message message) {
        Map<String, Object> map = new LinkedHashMap<>();
        if (message instanceof SystemMessage systemMessage) {
            map.put("type", "system");
            map.put("content", systemMessage.getText());
        } else if (message instanceof UserMessage userMessage) {
            map.put("type", "user");
            map.put("content", userMessage.getText());
        } else if (message instanceof AssistantMessage assistantMessage) {
            map.put("type", "assistant");
            map.put("content", assistantMessage.getText());
        } else if (message instanceof ToolResponseMessage toolResponseMessage) {
            map.put("type", "tool");
            map.put("content", toolResponseMessage.getText());
        } else {
            map.put("type", "unknown");
            map.put("content", message.getText());
        }
        return map;
    }

    private Message deserializeMessage(Map<String, Object> item) {
        String type = String.valueOf(item.get("type"));
        String content = item.get("content") == null ? "" : item.get("content").toString();
        return switch (type) {
            case "system" -> new SystemMessage(content);
            case "assistant" -> new AssistantMessage(content);
            case "tool" -> new ToolResponseMessage(List.of(
                    new ToolResponseMessage.ToolResponse("memory", "tool", content)));
            default -> new UserMessage(content);
        };
    }
}
