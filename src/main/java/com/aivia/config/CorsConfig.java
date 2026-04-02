package com.aivia.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.Arrays;

@Data
@Configuration
@ConfigurationProperties(prefix = "cors")
public class CorsConfig {

    private String[] allowedOrigins;
    private String[] allowedMethods;
    private String[] allowedHeaders;
    private Long maxAge;

    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowCredentials(true);
        config.setAllowedOriginPatterns(Arrays.asList(allowedOrigins != null ? allowedOrigins : new String[]{"*"}));
        config.setAllowedMethods(Arrays.asList(allowedMethods != null ? allowedMethods : new String[]{"*"}));
        config.setAllowedHeaders(Arrays.asList(allowedHeaders != null ? allowedHeaders : new String[]{"*"}));
        config.setMaxAge(maxAge != null ? maxAge : 3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return new CorsFilter(source);
    }
}
