package com.claude.Engineering.Iintelligence.controller;
import com.claude.Engineering.Iintelligence.dto.AnalysisRequest;
import com.claude.Engineering.Iintelligence.dto.AnalysisResponse;
import com.claude.Engineering.Iintelligence.service.ClaudeService;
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
    public AnalysisResponse  analyze(@RequestBody AnalysisRequest request) {
        String response = claudeService.analyzeCode(request.getCode(), request.getType());
        return new AnalysisResponse(response);
    }
}