package com.aivia.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "qwen")
public class QwenConfig {
    private String apiKey;
    private String baseUrl;
    private String model;
    private Integer timeout;
}
