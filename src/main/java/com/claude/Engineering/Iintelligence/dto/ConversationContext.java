package com.claude.Engineering.Iintelligence.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class ConversationContext {

    private List<String> previousFindings =
            new ArrayList<>();
}