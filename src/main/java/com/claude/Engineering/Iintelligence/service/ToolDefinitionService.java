package com.claude.Engineering.Iintelligence.service;

import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;

@Service
public class ToolDefinitionService {

    private final SyncMcpToolCallbackProvider mcpTools;
    private final ObjectMapper objectMapper;

    public ToolDefinitionService(
            SyncMcpToolCallbackProvider mcpTools,
            ObjectMapper objectMapper) {
        this.mcpTools = mcpTools;
        this.objectMapper = objectMapper;
    }

    public List<Map<String, Object>> getTools() throws JsonProcessingException {

        Map<String, Object> designTool = Map.of(
                "name", "search_design_document",
                "description", "Search internal design documentation for architecture guidance.",
                "input_schema", Map.of(
                        "type", "object",
                        "properties", Map.of(
                                "topic", Map.of(
                                        "type", "string",
                                        "description", "Topic to search"
                                )
                        ),
                        "required", List.of("topic")
                )
        );

        var jiraCallback = java.util.Arrays.stream(
                        mcpTools.getToolCallbacks()
                )
                .filter(tool -> tool.getToolDefinition()
                        .name().equals("search_jira_issue"))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "Jira MCP tool not discovered"
                ));

        var definition = jiraCallback.getToolDefinition();

        Map<String, Object> jiraTool = Map.of(
                "name", definition.name(),
                "description", definition.description(),
                "input_schema", objectMapper.readValue(
                        definition.inputSchema(),
                        Map.class
                )
        );

        Map<String, Object> codeSearchTool = Map.of(
                "name", "search_code_repository",
                "description",
                "Search the internal Java code repository for a class by name. "
                        + "Use this tool to retrieve class information, module details, "
                        + "and previously identified code issues.",

                "input_schema", Map.of(
                        "type", "object",
                        "properties", Map.of(
                                "className", Map.of(
                                        "type", "string",
                                        "description",
                                        "Java class name, for example AuthService"
                                )
                        ),
                        "required", List.of("className")
                )
        );

        return List.of(designTool, jiraTool, codeSearchTool);
    }
}