package com.example.novelscript.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * AI 剧本转换结果。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiScriptResult {

    private List<String> roles;

    private List<String> scenes;

    private String scriptText;

    private String analysisSummary;

    private String engineName;

    private Integer confidenceScore;

    private Integer dialogueCount;

    private Integer narrationCount;
}
