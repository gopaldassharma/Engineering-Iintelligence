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

    private static final String JSON_SCHEMA = """
        Return ONLY valid JSON.
        
        {
          "riskLevel":"LOW|MEDIUM|HIGH",
          "issues":["issue1"],
          "recommendations":["recommendation1"]
        }
        """;
    private static final String ARCHITECT_ROLE =
            "You are a senior Java architect.";

    private static final String BUG_REVIEWER_ROLE =
            "You are a senior Java code reviewer.";

    private static final String SECURITY_REVIEWER_ROLE =
            "You are a senior application security architect.";

    private static final String PERFORMANCE_REVIEWER_ROLE =
            "You are a senior performance engineer.";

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

    private String buildBasePrompt(
            String role,
            String findings,
            String task,
            String code) {

        return """
            %s

            %s

            Previous Findings:

            %s

            Code:

            %s
            """
                .formatted(
                        role,
                        task,
                        findings,
                        code
                );
    }

    private String buildPrompt(String code, AnalysisType type, ConversationContext context) {

        String findings = previousFindings(context);

        return switch (type) {

            case SUMMARY -> buildBasePrompt(
                    ARCHITECT_ROLE,
                    findings,
                    """
                    Analyze
                
                    """ + outputFormat(),
                    code
            );

            case BUG_REVIEW -> buildBasePrompt(
                    BUG_REVIEWER_ROLE,
                    findings,
                    """
                    Find:
                    1. Bugs
                    2. Null pointer risks
                    3. Logic issues
            
                    """ + outputFormat(),
                    code
            );

            case SECURITY_REVIEW -> buildBasePrompt(
                    SECURITY_REVIEWER_ROLE,
                    findings,
                    """
                    Find:
                    1. Security vulnerabilities
                    2. Input validation issues
                    3. Authentication issues
                    
                    """ + outputFormat(),
                    code
            );
               


            case PERFORMANCE_REVIEW -> buildBasePrompt(
                    PERFORMANCE_REVIEWER_ROLE,
                    findings,
                    """
                    Analyze the code for performance issues.
                    
                    Provide a detailed report including:
                    
                    1. Performance bottlenecks
                    2. Memory issues
                    3. Optimization opportunities
                    
                    """ + outputFormat(),
                    code);

        };
    }
    private String outputFormat() {
        return JSON_SCHEMA;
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
