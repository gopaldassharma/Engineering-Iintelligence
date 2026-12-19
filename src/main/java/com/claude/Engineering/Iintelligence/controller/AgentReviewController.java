package com.claude.Engineering.Iintelligence.controller;

import com.claude.Engineering.Iintelligence.service.PythonAgentService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/agent")
public class AgentReviewController {

    private final PythonAgentService pythonAgentService;

    public AgentReviewController(
            PythonAgentService pythonAgentService) {
        this.pythonAgentService = pythonAgentService;
    }

    @PostMapping("/analyze")
    public Map<String, String> analyze(
            @RequestBody Map<String, String> request) {

        String prompt = request.get("prompt");

        if (prompt == null || prompt.isBlank()) {
            throw new IllegalArgumentException(
                    "Review prompt cannot be empty"
            );
        }

        String review = pythonAgentService.review(prompt);

        return Map.of("review", review);
    }
}