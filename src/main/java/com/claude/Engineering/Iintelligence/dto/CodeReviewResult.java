package com.claude.Engineering.Iintelligence.dto;

import lombok.Data;

import java.util.List;

@Data
public class CodeReviewResult {

    private String riskLevel;

    private List<String> issues;

    private List<String> recommendations;
}