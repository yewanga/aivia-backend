package com.aivia.service;

import com.aivia.dto.ChatMessage;
import com.aivia.dto.SessionHistory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
@Slf4j
public class SessionService {

    private final Map<String, List<ChatMessage>> sessions = new ConcurrentHashMap<>();
    private final Map<String, String> messageToResponseId = new ConcurrentHashMap<>();

    public String createSession() {
        String sessionId = UUID.randomUUID().toString();
        sessions.put(sessionId, new ArrayList<>());
        log.info("Created new session: {}", sessionId);
        return sessionId;
    }

    public List<ChatMessage> getSessionHistory(String sessionId) {
        return sessions.getOrDefault(sessionId, new ArrayList<>());
    }

    public void addMessage(String sessionId, ChatMessage message) {
        sessions.computeIfAbsent(sessionId, k -> new ArrayList<>()).add(message);
    }

    public void saveResponseId(String messageId, String responseId) {
        messageToResponseId.put(messageId, responseId);
    }

    public String getResponseId(String messageId) {
        return messageToResponseId.get(messageId);
    }

    public void clearSession(String sessionId) {
        sessions.remove(sessionId);
        log.info("Cleared session: {}", sessionId);
    }

    public SessionHistory getSession(String sessionId) {
        return new SessionHistory(sessionId, getSessionHistory(sessionId));
    }
}
