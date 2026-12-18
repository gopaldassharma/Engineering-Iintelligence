package com.claude.Engineering.Iintelligence.config;

import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import io.modelcontextprotocol.client.McpSyncClient;
import java.util.List;
import java.util.Map;

import io.modelcontextprotocol.spec.McpSchema;

@Configuration
public class McpClientVerification {

    @Bean
    CommandLineRunner verifyMcpTools(
            SyncMcpToolCallbackProvider mcpTools,
            List<McpSyncClient> mcpClients) {

        return args -> {

            for (McpSyncClient client : mcpClients) {

                var resources = client.listResources();

                resources.resources().forEach(resource -> {
                    System.out.println(
                            "MCP Resource: " + resource.name()
                    );
                    System.out.println(
                            "Resource URI: " + resource.uri()
                    );

                });
                var resourceResult = client.readResource(
                        new McpSchema.ReadResourceRequest(
                                "architecture://authentication"
                        )
                );

                for (var content : resourceResult.contents()) {

                    if (content instanceof McpSchema.TextResourceContents text) {
                        System.out.println("Resource URI: " + text.uri());
                        System.out.println("Architecture Document:");
                        System.out.println(text.text());
                    }
                }

                var prompts = client.listPrompts();

                prompts.prompts().forEach(prompt ->
                        System.out.println(
                                "MCP Prompt: " + prompt.name()
                        )
                );

                var promptResult = client.getPrompt(
                        new McpSchema.GetPromptRequest(
                                "security-review",
                                Map.of("serviceName", "AuthService")
                        )
                );

                System.out.println("Security Review Prompt:");

                for (var message : promptResult.messages()) {

                    if (message.content() instanceof McpSchema.TextContent text) {
                        System.out.println(text.text());
                    }
                }
            }


            var tools = mcpTools.getToolCallbacks();

            System.out.println("Discovered MCP tools: " + tools.length);

            for (var tool : tools) {
                System.out.println(
                        "MCP Tool: " +
                                tool.getToolDefinition().name()
                );
                System.out.println(
                        "Description: " +
                                tool.getToolDefinition().description()
                );

                System.out.println(
                        "Input Schema: " +
                                tool.getToolDefinition().inputSchema()
                );
            }

            var jiraTool = java.util.Arrays.stream(tools)
                    .filter(tool -> tool.getToolDefinition()
                            .name().equals("search_jira_issue"))
                    .findFirst()
                    .orElseThrow(() -> new IllegalStateException(
                            "Jira MCP tool not discovered"
                    ));

                String result = jiraTool.call("""
                    {"issueKey":"ENG-101"}
                    """);
                System.out.println("Remote MCP Result:");
                System.out.println(result);
        };
    }
}