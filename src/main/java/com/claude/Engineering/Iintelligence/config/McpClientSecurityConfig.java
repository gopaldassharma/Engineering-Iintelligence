package com.claude.Engineering.Iintelligence.config;

import io.modelcontextprotocol.client.transport.customizer.McpSyncHttpClientRequestCustomizer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Configuration
public class McpClientSecurityConfig {

    @Bean
    public McpSyncHttpClientRequestCustomizer mcpAuthCustomizer(
            @Value("${mcp.auth.username}") String username,
            @Value("${mcp.auth.password}") String password) {

        String credentials = username + ":" + password;

        String encoded = Base64.getEncoder()
                .encodeToString(
                        credentials.getBytes(StandardCharsets.UTF_8)
                );

        return (builder, method, endpoint, body, context) ->
                builder.header("Authorization", "Basic " + encoded);
    }
}