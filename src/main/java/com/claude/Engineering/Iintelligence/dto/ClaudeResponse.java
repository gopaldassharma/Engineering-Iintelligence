package com.claude.Engineering.Iintelligence.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ClaudeResponse {

    @JsonProperty("stop_reason")
    private String stopReason;

    private List<Content> content;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Content {

        private String type;

        private String text;

        private String id;

        private String name;

        private Map<String, Object> input;
    }
}