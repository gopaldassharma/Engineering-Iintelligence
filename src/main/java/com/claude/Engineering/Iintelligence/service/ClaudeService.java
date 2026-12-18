package com.claude.Engineering.Iintelligence.service;

import com.claude.Engineering.Iintelligence.dto.AnalysisType;
import com.claude.Engineering.Iintelligence.dto.ClaudeResponse;
import com.claude.Engineering.Iintelligence.dto.CodeReviewResult;
import com.claude.Engineering.Iintelligence.dto.ConversationContext;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.spec.McpSchema;

@Service
public class ClaudeService {

    private final RestClient restClient;

    private final ToolDefinitionService toolDefinitionService;

    private final DesignDocumentService designDocumentService;

    private final JiraSearchService jiraSearchService;

    private final CodeRepositoryService codeRepositoryService;

    private final ObjectMapper objectMapper;

    private final SyncMcpToolCallbackProvider mcpTools;

    private final List<McpSyncClient> mcpClients;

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

    private static final Map<String, Object> REVIEW_OUTPUT_CONFIG =
            Map.of(
                    "format", Map.of(
                            "type", "json_schema",
                            "schema", Map.of(
                                    "type", "object",
                                    "properties", Map.of(
                                            "riskLevel", Map.of(
                                                    "type", "string",
                                                    "enum", List.of("LOW", "MEDIUM", "HIGH")
                                            ),
                                            "issues", Map.of(
                                                    "type", "array",
                                                    "items", Map.of("type", "string")
                                            ),
                                            "recommendations", Map.of(
                                                    "type", "array",
                                                    "items", Map.of("type", "string")
                                            )
                                    ),
                                    "required", List.of(
                                            "riskLevel",
                                            "issues",
                                            "recommendations"
                                    ),
                                    "additionalProperties", false
                            )
                    )
            );

    public ClaudeService(RestClient restClient, ToolDefinitionService toolDefinitionService, DesignDocumentService designDocumentService, JiraSearchService jiraSearchService, CodeRepositoryService codeRepositoryService, ObjectMapper objectMapper, SyncMcpToolCallbackProvider mcpTools, List<McpSyncClient> mcpClients) {
        this.restClient = restClient;
        this.toolDefinitionService = toolDefinitionService;
        this.designDocumentService = designDocumentService;
        this.jiraSearchService = jiraSearchService;
        this.codeRepositoryService = codeRepositoryService;
        this.objectMapper = objectMapper;
        this.mcpTools = mcpTools;
        this.mcpClients = mcpClients;
    }

    public String testConnection() {
        return "Claude service ready";
    }

    public CodeReviewResult analyzeCode(
            String code,
            AnalysisType type,
            ConversationContext context) throws JsonProcessingException {

        String prompt = buildPrompt(code, type, context);

        if (type == AnalysisType.SECURITY_REVIEW) {
            prompt = getMcpSecurityContext() + "\n" + prompt;
        }

        List<Map<String, Object>> messages = new ArrayList<>();

        messages.add(Map.of(
                "role", "user",
                "content", prompt
        ));

        final int maxToolRounds = 5;

        for (int round = 0; round <= maxToolRounds; round++) {

            Map<String, Object> requestBody = Map.of(
                    "model", "claude-sonnet-5-5",
                    "max_tokens", 2000,
                    "tools", toolDefinitionService.getTools(),
                    "messages", messages,
                    "output_config", REVIEW_OUTPUT_CONFIG
            );

            JsonNode response = restClient.post()
                    .uri(baseUrl + "/v1/messages")
                    .header("x-api-key", apiKey)
                    .header("anthropic-version", "2023-06-01")
                    .header("content-type", "application/json")
                    .body(requestBody)
                    .retrieve()
                    .body(JsonNode.class);

            if (response == null) {
                throw new IllegalStateException("Empty Claude API response");
            }

            String stopReason = response.path("stop_reason").asText();

            System.out.println("Round: " + round);
            System.out.println("Stop Reason: " + stopReason);

            JsonNode contentBlocks = response.path("content");

            // Claude finished generating its response
            if ("end_turn".equals(stopReason)) {

                String jsonResponse = null;

                for (JsonNode block : contentBlocks) {
                    if ("text".equals(block.path("type").asText())) {
                        jsonResponse = block.path("text").asText();
                        break;
                    }
                }

                if (jsonResponse == null || jsonResponse.isBlank()) {
                    throw new IllegalStateException(
                            "Claude returned no final text response"
                    );
                }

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

                return objectMapper.readValue(
                        jsonResponse.trim(),
                        CodeReviewResult.class
                );
            }

            if (!"tool_use".equals(stopReason)) {
                throw new IllegalStateException(
                        "Unexpected Claude stop reason: " + stopReason
                );
            }

            if (round == maxToolRounds) {
                throw new IllegalStateException(
                        "Maximum tool execution rounds exceeded"
                );
            }

            List<Map<String, Object>> toolResults = new ArrayList<>();

            for (JsonNode block : contentBlocks) {

                if (!"tool_use".equals(block.path("type").asText())) {
                    continue;
                }

                String toolName = block.path("name").asText();
                String toolId = block.path("id").asText();
                JsonNode input = block.path("input");

                String result;
                boolean isError = false;

                try {

                    result = switch (toolName) {

                        case "search_design_document" ->
                                designDocumentService.searchDesignDocument(
                                        input.path("topic").asText(null)
                                );

                        case "search_jira_issue" -> {

                            var jiraTool = java.util.Arrays.stream(
                                            mcpTools.getToolCallbacks()
                                    )
                                    .filter(tool -> tool.getToolDefinition()
                                            .name().equals("search_jira_issue"))
                                    .findFirst()
                                    .orElseThrow(() -> new IllegalStateException(
                                            "Jira MCP tool not available"
                                    ));

                            yield jiraTool.call(input.toString());
                        }

                        case "search_code_repository" ->
                                codeRepositoryService.searchCodeRepository(
                                        input.path("className").asText(null)
                                );

                        default -> throw new IllegalArgumentException(
                                "Unknown tool: " + toolName
                        );
                    };

                } catch (IllegalArgumentException e) {

                    isError = true;
                    result = "Invalid tool request: " + e.getMessage();

                } catch (Exception e) {

                    isError = true;
                    result = "Tool execution failed. Continue without this information.";
                }

                toolResults.add(Map.of(
                        "type", "tool_result",
                        "tool_use_id", toolId,
                        "content", result,
                        "is_error", isError
                ));

                System.out.println("Tool Selected: " + toolName);
                System.out.println("Tool Error: " + isError);
            }

            // Preserve all assistant content blocks, including tool calls.
            // This avoids losing additional content such as thinking blocks.
            messages.add(Map.of(
                    "role", "assistant",
                    "content", objectMapper.convertValue(
                            contentBlocks,
                            Object.class
                    )
            ));

            messages.add(Map.of(
                    "role", "user",
                    "content", toolResults
            ));
        }

        throw new IllegalStateException(
                "Claude did not complete within the configured limit"
        );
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

    private String getMcpSecurityContext() {

        if (mcpClients.size() != 1) {
            throw new IllegalStateException(
                    "Expected exactly one MCP server connection"
            );
        }

        McpSyncClient client = mcpClients.get(0);

        var resource = client.readResource(
                new McpSchema.ReadResourceRequest(
                        "architecture://authentication"
                )
        );

        StringBuilder architecture = new StringBuilder();

        for (var content : resource.contents()) {
            if (content instanceof McpSchema.TextResourceContents text) {
                architecture.append(text.text()).append("\n");
            }
        }

        var prompt = client.getPrompt(
                new McpSchema.GetPromptRequest(
                        "security-review",
                        Map.of("serviceName", "Java service under review")
                )
        );

        StringBuilder instructions = new StringBuilder();

        for (var message : prompt.messages()) {
            if (message.content() instanceof McpSchema.TextContent text) {
                instructions.append(text.text()).append("\n");
            }
        }
        System.out.println("MCP Resource Retrieved: " + !architecture.isEmpty());
        System.out.println("MCP Prompt Retrieved: " + !instructions.isEmpty());
        return """
            MCP Security Review Instructions:
            %s

            MCP Architecture Reference:
            %s
            """.formatted(instructions, architecture);
    }
}
