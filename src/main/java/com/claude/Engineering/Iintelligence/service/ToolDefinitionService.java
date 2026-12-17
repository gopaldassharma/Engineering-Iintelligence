package com.claude.Engineering.Iintelligence.service;

import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;

@Service
public class ToolDefinitionService {

    public List<Map<String, Object>> getTools() {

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

        Map<String, Object> jiraTool = Map.of(
                "name", "search_jira_issue",
                "description", "Retrieve details of a Jira issue using its issue key, such as ENG-101.",
                "input_schema", Map.of(
                        "type", "object",
                        "properties", Map.of(
                                "issueKey", Map.of(
                                        "type", "string",
                                        "description", "Jira issue key, e.g. ENG-101"
                                )
                        ),
                        "required", List.of("issueKey")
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