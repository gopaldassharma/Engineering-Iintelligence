package com.claude.Engineering.Iintelligence.service;

import com.claude.Engineering.Iintelligence.dto.ClaudeResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class ClaudeService {

    private final RestClient restClient;

    @Value("${anthropic.api.key}")
    private String apiKey;

    @Value("${anthropic.base-url}")
    private String baseUrl;

    public ClaudeService(RestClient restClient) {
        this.restClient = restClient;
    }

    public String testConnection() {
        return "Claude service ready";
    }

    public String analyzeCode(String code) {

        Map<String, Object> requestBody = Map.of(
                "model", "claude-sonnet-5-5",
                "max_tokens", 300,
                "messages", List.of(
                        Map.of(
                                "role", "user",
                                "content", code
                        )
                )
        );
        ClaudeResponse claudeResponse = restClient.post()
                .uri(baseUrl + "/v1/messages")
                .header("x-api-key", apiKey)
                .header("anthropic-version", "2023-06-01")
                .header("content-type", "application/json")
                .body(requestBody)
                .retrieve()
                .body(ClaudeResponse.class);
        return claudeResponse.getContent()
                .stream()
                .map(ClaudeResponse.Content::getText)
                .filter(Objects::nonNull)
                .findFirst()
                .orElse("No response received");
    }
}
