package com.claude.Engineering.Iintelligence.service;

import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;

@Service
public class ToolDefinitionService {

    public List<Map<String, Object>> getTools() {

        return List.of(
                Map.of(
                        "name", "search_design_document",
                        "description",
                        "Search internal design documentation for architecture and implementation guidance about a given topic.",

                        "input_schema", Map.of(
                                "type", "object",
                                "properties", Map.of(
                                        "topic", Map.of(
                                                "type", "string",
                                                "description", "Topic to search, such as authentication"
                                        )
                                ),
                                "required", List.of("topic")
                        )
                )
        );
    }
}