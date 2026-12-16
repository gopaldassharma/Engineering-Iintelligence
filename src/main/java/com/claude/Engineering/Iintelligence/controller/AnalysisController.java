package com.claude.Engineering.Iintelligence.controller;
import com.claude.Engineering.Iintelligence.dto.AnalysisRequest;
import com.claude.Engineering.Iintelligence.dto.AnalysisResponse;
import com.claude.Engineering.Iintelligence.dto.CodeReviewResult;
import com.claude.Engineering.Iintelligence.service.ClaudeService;
import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AnalysisController {

    private final ClaudeService claudeService;

    @GetMapping("/test")
    public String test() {
        return claudeService.testConnection();
    }

    @PostMapping("/analyze")
    public CodeReviewResult   analyze(@RequestBody AnalysisRequest request) throws JsonProcessingException {
        CodeReviewResult response = claudeService.analyzeCode(request.getCode(), request.getType(), request.getContext());
        return response;
    }
}