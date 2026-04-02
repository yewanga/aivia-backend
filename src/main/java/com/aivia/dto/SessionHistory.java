package com.aivia.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SessionHistory {
    private String sessionId;
    private List<ChatMessage> messages;
}
