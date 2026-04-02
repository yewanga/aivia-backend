package com.aivia.service;

import com.aivia.config.QwenConfig;
import com.aivia.dto.ChatMessage;
import com.aivia.dto.ChatRequest;
import com.aivia.dto.ChatResponse;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChatService {

    private final QwenConfig qwenConfig;
    private final SessionService sessionService;
    private final OkHttpClient httpClient = new OkHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public ChatResponse chat(ChatRequest request) {
        String messageId = UUID.randomUUID().toString();
        String sessionId = request.getSessionId();

        if (sessionId == null || sessionId.isEmpty()) {
            sessionId = sessionService.createSession();
        }

        // 保存用户消息
        ChatMessage userMessage = new ChatMessage();
        userMessage.setMessageId(UUID.randomUUID().toString());
        userMessage.setRole("user");
        userMessage.setContent(request.getMessage());
        userMessage.setTimestamp(Instant.now().toEpochMilli());
        sessionService.addMessage(sessionId, userMessage);

        // 构建请求体
        String requestBody = buildRequestBody(request);
        log.debug("Qwen API request: {}", requestBody);

        // 调用通义千问API
        String responseText;
        String responseId;
        try {
            Response response = callQwenApi(requestBody);
            String responseBody = response.body().string();
            log.debug("Qwen API response: {}", responseBody);

            JsonNode jsonNode = objectMapper.readTree(responseBody);
            responseText = jsonNode.path("output_text").asText();
            responseId = jsonNode.path("id").asText();

            // 保存AI回复
            ChatMessage assistantMessage = new ChatMessage();
            assistantMessage.setMessageId(messageId);
            assistantMessage.setRole("assistant");
            assistantMessage.setContent(responseText);
            assistantMessage.setTimestamp(Instant.now().toEpochMilli());
            sessionService.addMessage(sessionId, assistantMessage);

            // 保存responseId用于上下文
            sessionService.saveResponseId(messageId, responseId);

        } catch (IOException e) {
            log.error("Error calling Qwen API", e);
            responseText = "抱歉，调用AI服务失败：" + e.getMessage();
            responseId = null;
        }

        ChatResponse chatResponse = new ChatResponse();
        chatResponse.setMessageId(messageId);
        chatResponse.setResponse(responseText);
        chatResponse.setSessionId(sessionId);
        chatResponse.setPreviousResponseId(request.getPreviousResponseId());

        return chatResponse;
    }

    private String buildRequestBody(ChatRequest request) {
        StringBuilder builder = new StringBuilder();
        builder.append("{");
        builder.append("\"model\":\"").append(qwenConfig.getModel()).append("\",");
        builder.append("\"input\":\"").append(escapeJson(request.getMessage())).append("\"");

        // 如果有上下文（文件内容），添加到input中
        if (request.getContext() != null && !request.getContext().isEmpty()) {
            String fullInput = "文件内容：\n" + request.getContext() + "\n\n用户问题：\n" + request.getMessage();
            builder = new StringBuilder();
            builder.append("{");
            builder.append("\"model\":\"").append(qwenConfig.getModel()).append("\",");
            builder.append("\"input\":\"").append(escapeJson(fullInput)).append("\"");
        }

        // 如果有previous_response_id，用于保持上下文
        if (request.getPreviousResponseId() != null && !request.getPreviousResponseId().isEmpty()) {
            builder.append(",\"previous_response_id\":\"").append(request.getPreviousResponseId()).append("\"");
        }

        builder.append("}");
        return builder.toString();
    }

    private Response callQwenApi(String requestBody) throws IOException {
        RequestBody body = RequestBody.create(
                requestBody,
                MediaType.parse("application/json; charset=utf-8")
        );

        Request httpRequest = new Request.Builder()
                .url(qwenConfig.getBaseUrl() + "/responses")
                .addHeader("Authorization", "Bearer " + qwenConfig.getApiKey())
                .addHeader("Content-Type", "application/json")
                .post(body)
                .build();

        return httpClient.newCall(httpRequest).execute();
    }

    private String escapeJson(String text) {
        if (text == null) {
            return "";
        }
        return text.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
