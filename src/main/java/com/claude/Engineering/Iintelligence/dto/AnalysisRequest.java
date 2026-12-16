package com.claude.Engineering.Iintelligence.dto;

import lombok.Data;

@Data
public class AnalysisRequest {
    private String code;
    private AnalysisType type;
    private ConversationContext context;
}
