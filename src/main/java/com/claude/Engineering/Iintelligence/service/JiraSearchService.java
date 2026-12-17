package com.claude.Engineering.Iintelligence.service;

import org.springframework.stereotype.Service;

@Service
public class JiraSearchService {

    public String searchJiraIssue(String issueKey) {

        return switch (issueKey.toUpperCase()) {

            case "ENG-101" -> """
                    Issue: ENG-101
                    Title: Authentication vulnerability
                    Status: IN PROGRESS
                    Priority: HIGH

                    Description:
                    Remove hardcoded credentials from AuthService.
                    Implement Spring Security authentication.
                    """;

            case "ENG-102" -> """
                    Issue: ENG-102
                    Title: Improve API performance
                    Status: OPEN
                    Priority: MEDIUM

                    Description:
                    Optimize database queries.
                    Add pagination.
                    """;

            default -> "No Jira issue found for: " + issueKey;
        };
    }
}