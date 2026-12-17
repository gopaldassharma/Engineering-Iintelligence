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

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class ClaudeService {

    private final RestClient restClient;

    private final ToolDefinitionService toolDefinitionService;

    private final DesignDocumentService designDocumentService;

    private final JiraSearchService jiraSearchService;

    private final CodeRepositoryService codeRepositoryService;

    private final ObjectMapper objectMapper;

    @Value("${anthropic.api.key}")
    private String apiKey;

    @Value("${anthropic.base-url}")
    private String baseUrl;

    private static final String JSON_SCHEMA = """
          If a tool returns an error:
        - Do not invent missing tool data.
        - Continue analyzing the supplied code when possible.
        - Clearly state that external verification was unavailable.
        - Do not present unverified findings as confirmed by a tool.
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

    public ClaudeService(RestClient restClient, ToolDefinitionService toolDefinitionService, DesignDocumentService designDocumentService, JiraSearchService jiraSearchService, CodeRepositoryService codeRepositoryService, ObjectMapper objectMapper) {
        this.restClient = restClient;
        this.toolDefinitionService = toolDefinitionService;
        this.designDocumentService = designDocumentService;
        this.jiraSearchService = jiraSearchService;
        this.codeRepositoryService = codeRepositoryService;
        this.objectMapper = objectMapper;
    }

    public String testConnection() {
        return "Claude service ready";
    }

    public CodeReviewResult analyzeCode(String code, AnalysisType type,  ConversationContext context) throws JsonProcessingException {
        String prompt = buildPrompt(code, type, context);
        Map<String, Object> requestBody = Map.of(
                "model", "claude-sonnet-5-5",
                "tools", toolDefinitionService.getTools(),
                "max_tokens", 2000,
                "messages", List.of(
                        Map.of(
                                "role", "user",
                                "content", prompt
                        )
                )
        );
        ClaudeResponse response = restClient.post()
                .uri(baseUrl + "/v1/messages")
                .header("x-api-key", apiKey)
                .header("anthropic-version", "2023-06-01")
                .header("content-type", "application/json")
                .body(requestBody)
                .retrieve()
                .body(ClaudeResponse.class);
        if ("tool_use".equals(response.getStopReason())) {

            List<Map<String, Object>> toolResults = new ArrayList<>();

            for (ClaudeResponse.Content content : response.getContent()) {

                if (!"tool_use".equals(content.getType())) {
                    continue;
                }

                String result;
                boolean isError = false;

                try {

                    result = switch (content.getName()) {

                        case "search_design_document" ->
                                designDocumentService.searchDesignDocument(
                                        (String) content.getInput().get("topic")
                                );

                        case "search_jira_issue" ->
                                jiraSearchService.searchJiraIssue(
                                        (String) content.getInput().get("issueKey")
                                );

                        case "search_code_repository" ->
                                codeRepositoryService.searchCodeRepository(
                                        (String) content.getInput().get("className")
                                );

                        default -> throw new IllegalArgumentException(
                                "Unknown tool: " + content.getName()
                        );
                    };

                } catch (IllegalArgumentException e) {

                    isError = true;
                    result = "Invalid tool request: " + e.getMessage();

                } catch (Exception e) {

                    isError = true;
                    result = "Tool execution failed. Please retry or continue without this information.";
                }

                toolResults.add(Map.of(
                        "type", "tool_result",
                        "tool_use_id", content.getId(),
                        "content", result,
                        "is_error", isError
                ));

                System.out.println("Tool: " + content.getName());
                System.out.println("Tool Error: " + isError);
            }

            System.out.println("Tool Results: " + toolResults);

            List<Map<String, Object>> assistantContent = new ArrayList<>();

            for (ClaudeResponse.Content content : response.getContent()) {

                if ("tool_use".equals(content.getType())) {
                    assistantContent.add(Map.of(
                            "type", "tool_use",
                            "id", content.getId(),
                            "name", content.getName(),
                            "input", content.getInput()
                    ));
                } else if ("text".equals(content.getType())) {
                    assistantContent.add(Map.of(
                            "type", "text",
                            "text", content.getText()
                    ));
                }
            }

            List<Map<String, Object>> messages = List.of(
                    Map.of(
                            "role", "user",
                            "content", prompt
                    ),
                    Map.of(
                            "role", "assistant",
                            "content", assistantContent
                    ),
                    Map.of(
                            "role", "user",
                            "content", toolResults
                    )
            );

            Map<String, Object> nextRequest = Map.of(
                    "model", "claude-sonnet-5-5",
                    "max_tokens", 2000,
                    "tools", toolDefinitionService.getTools(),
                    "messages", messages
            );

            response = restClient.post()
                    .uri(baseUrl + "/v1/messages")
                    .header("x-api-key", apiKey)
                    .header("anthropic-version", "2023-06-01")
                    .body(nextRequest)
                    .retrieve()
                    .body(ClaudeResponse.class);
        }

        String jsonResponse = response.getContent()
                .stream()
                .map(ClaudeResponse.Content::getText)
                .filter(Objects::nonNull)
                .findFirst()
                .orElse("No response received");

        jsonResponse = jsonResponse.trim();

        if (jsonResponse.startsWith("```json")) {
            jsonResponse = jsonResponse.substring(7);
        } else if (jsonResponse.startsWith("```")) {
            jsonResponse = jsonResponse.substring(3);
        }

        if (jsonResponse.endsWith("```")) {
            jsonResponse = jsonResponse.substring(
                    0, jsonResponse.length() - 3
            );
        }

        jsonResponse = jsonResponse.trim();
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
