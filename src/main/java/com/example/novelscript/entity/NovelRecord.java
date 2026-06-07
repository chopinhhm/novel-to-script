package com.example.novelscript.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 小说转剧本历史记录实体。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NovelRecord {

    private Long id;

    private String originalText;

    private String scriptText;

    private String roles;

    private String scenes;

    private String analysisSummary;

    private String engineName;

    private Integer confidenceScore;

    private Integer dialogueCount;

    private Integer narrationCount;

    private LocalDateTime createTime;
}
