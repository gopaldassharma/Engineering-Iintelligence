package com.claude.Engineering.Iintelligence.service;

import org.springframework.stereotype.Service;

@Service
public class CodeRepositoryService {

    public String searchCodeRepository(String className) {
        if (className == null || className.isBlank()) {
            throw new IllegalArgumentException(
                    "Class name is required"
            );
        }
        return switch (className.toLowerCase()) {

            case "authservice" -> """
                    Class: AuthService
                    Module: authentication-service

                    Findings:
                    - Hardcoded credentials
                    - Missing input validation
                    - No Spring Security integration
                    """;

            case "userservice" -> """
                    Class: UserService
                    Module: user-management-service

                    Findings:
                    - Missing null checks
                    - No exception handling
                    """;

            default -> "No code found for class: " + className;
        };
    }
}