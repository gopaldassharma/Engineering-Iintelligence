package com.claude.Engineering.Iintelligence.service;

import org.springframework.stereotype.Service;

@Service
public class DesignDocumentService {

    public String searchDesignDocument(String topic) {

        if ("authentication".equalsIgnoreCase(topic)) {
            return """
                    Authentication Design:
                    - Use Spring Security
                    - Store passwords using BCrypt
                    - Implement JWT authentication
                    - Validate incoming requests
                    """;
        }

        return "No design document found for: " + topic;
    }
}