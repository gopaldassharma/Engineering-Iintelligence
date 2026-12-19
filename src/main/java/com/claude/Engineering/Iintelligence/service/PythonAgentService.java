package com.claude.Engineering.Iintelligence.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Service
public class PythonAgentService {

    private final RestClient restClient;

    public PythonAgentService(
            RestClient.Builder builder,
            @Value("${engineering.agent.url}") String agentUrl) {

        this.restClient = builder
                .baseUrl(agentUrl)
                .build();
    }

    public String review(String prompt) {

        Map<String, Object> response = restClient.post()
                .uri("/agent/review")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("prompt", prompt))
                .retrieve()
                .body(Map.class);

        if (response == null || response.get("review") == null) {
            throw new IllegalStateException(
                    "Python Agent returned no review"
            );
        }

        return response.get("review").toString();
    }
}