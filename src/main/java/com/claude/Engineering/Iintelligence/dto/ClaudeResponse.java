package com.claude.Engineering.Iintelligence.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.util.List;
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class ClaudeResponse {

    private List<Content> content;

    @JsonIgnoreProperties(ignoreUnknown = true)
    @Data
    public static class Content {
        private String text;
    }
}
