package com.claude.Engineering.Iintelligence.service;

import com.claude.Engineering.Iintelligence.dto.AnalysisType;
import com.claude.Engineering.Iintelligence.dto.ClaudeResponse;
import com.claude.Engineering.Iintelligence.dto.CodeReviewResult;
import com.claude.Engineering.Iintelligence.dto.ConversationContext;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class ClaudeService {

    private final RestClient restClient;

    private final ObjectMapper objectMapper;

    @Value("${anthropic.api.key}")
    private String apiKey;

    @Value("${anthropic.base-url}")
    private String baseUrl;

    public ClaudeService(RestClient restClient, ObjectMapper objectMapper) {
        this.restClient = restClient;
        this.objectMapper = objectMapper;
    }

    public String testConnection() {
        return "Claude service ready";
    }

    public CodeReviewResult analyzeCode(String code, AnalysisType type,  ConversationContext context) throws JsonProcessingException {
        String prompt = buildPrompt(code, type, context);
        Map<String, Object> requestBody = Map.of(
                "model", "claude-sonnet-5-5",
                "max_tokens", 2000,
                "messages", List.of(
                        Map.of(
                                "role", "user",
                                "content", prompt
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
        String jsonResponse = claudeResponse.getContent()
                .stream()
                .map(ClaudeResponse.Content::getText)
                .filter(Objects::nonNull)
                .findFirst()
                .orElse("No response received");
        try {
            return objectMapper.readValue(
                    jsonResponse,
                    CodeReviewResult.class
            );
        } catch (Exception e) {
            throw new RuntimeException(
                    "Failed to parse Claude JSON: " + jsonResponse,
                    e
            );
        }
    }

    private String buildPrompt(String code, AnalysisType type, ConversationContext context) {

        String findings = previousFindings(context);

        return switch (type) {

            case SUMMARY -> """
                You are a senior Java architect.
                Previous Findings: 
                %s
                %s
                
                Analyze:
                
                %s
                """.formatted(findings, outputFormat(), code);

            case BUG_REVIEW -> """
                You are a senior Java code reviewer.
            
                Find:
                1. Bugs
                2. Null pointer risks
                3. Logic issues
                
                Previous Findings: 
                %s
                %s
            
                Code:
                %s
                """.formatted(findings, outputFormat(), code);

            case SECURITY_REVIEW -> """
                You are a senior application security architect.

                Find:
                1. Security vulnerabilities
                2. Input validation issues
                3. Authentication issues
                Previous Findings: 
                %s
                %s
                
                Code:
                %s
                """.formatted(findings, outputFormat(), code);

            case PERFORMANCE_REVIEW -> """
                You are a senior performance engineer.

                Find:
                1. Performance bottlenecks
                2. Memory issues
                3. Optimization opportunities
                
                Previous Findings: 
                %s
                %s
                Code:
                %s
                """.formatted(findings, outputFormat(), code);
        };
    }
    private String outputFormat() {
        return """
    Return ONLY valid JSON.

    {
      "riskLevel":"LOW|MEDIUM|HIGH",
      "issues":[
        "issue1"
      ],
      "recommendations":[
        "recommendation1"
      ]
    }
    """;
    }

    private String previousFindings(
            ConversationContext context) {

        if (context == null ||
                context.getPreviousFindings() == null ||
                context.getPreviousFindings().isEmpty()) {
            return "No previous findings.";
        }

        return String.join(
                "\n",
                context.getPreviousFindings()
        );
    }
}
