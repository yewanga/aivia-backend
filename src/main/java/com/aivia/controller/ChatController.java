package com.aivia.controller;

import com.aivia.dto.ChatRequest;
import com.aivia.dto.ChatResponse;
import com.aivia.dto.SessionHistory;
import com.aivia.service.ChatService;
import com.aivia.service.SessionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin
public class ChatController {

    private final ChatService chatService;
    private final SessionService sessionService;

    @PostMapping
    public ResponseEntity<ChatResponse> chat(@RequestBody ChatRequest request) {
        log.info("Received chat request: sessionId={}, message={}",
                request.getSessionId(),
                request.getMessage());

        ChatResponse response = chatService.chat(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/session/{sessionId}")
    public ResponseEntity<SessionHistory> getSession(@PathVariable String sessionId) {
        log.info("Getting session history: {}", sessionId);
        SessionHistory session = sessionService.getSession(sessionId);
        return ResponseEntity.ok(session);
    }

    @DeleteMapping("/session/{sessionId}")
    public ResponseEntity<Void> clearSession(@PathVariable String sessionId) {
        log.info("Clearing session: {}", sessionId);
        sessionService.clearSession(sessionId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/session/new")
    public ResponseEntity<String> createSession() {
        String sessionId = sessionService.createSession();
        log.info("Created new session: {}", sessionId);
        return ResponseEntity.ok(sessionId);
    }
}
