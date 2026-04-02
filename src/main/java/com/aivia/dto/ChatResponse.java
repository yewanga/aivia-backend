package com.aivia.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatResponse {
    private String messageId;
    private String response;
    private String sessionId;
    private String previousResponseId;
}
