package com.example.novelscript.service;

import com.example.novelscript.entity.AiScriptResult;
import com.example.novelscript.util.NovelParserUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 本地 AI 剧本引擎。
 *
 * <p>当前版本不依赖外部大模型接口，采用规则理解、上下文补全、结构化评分的方式模拟 AI 分析流程。
 * 后续可在该接口下替换为大模型服务。</p>
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class LocalAiScriptEngine implements AiScriptEngine {

    private static final String ENGINE_NAME = "Local-Rule-Fallback-Engine v1.0";

    private final OpenAiCompatibleLargeModelClient largeModelClient;

    @Override
    public AiScriptResult generateScript(String novelText) {
        if (largeModelClient.isConfigured()) {
            try {
                return largeModelClient.generateScript(novelText);
            } catch (Exception exception) {
                log.warn("大模型调用失败，使用本地兜底解析：{}", exception.getMessage());
            }
        }
        NovelParserUtil.ParseResult parseResult = NovelParserUtil.parse(novelText);
        int confidenceScore = calculateConfidence(parseResult);
        String analysisSummary = buildAnalysisSummary(parseResult, confidenceScore);

        return AiScriptResult.builder()
                .roles(parseResult.getRoles())
                .scenes(parseResult.getScenes())
                .scriptText(parseResult.getScriptText())
                .analysisSummary(analysisSummary)
                .engineName(ENGINE_NAME)
                .confidenceScore(confidenceScore)
                .dialogueCount(parseResult.getDialogueCount())
                .narrationCount(parseResult.getNarrationCount())
                .build();
    }

    private int calculateConfidence(NovelParserUtil.ParseResult parseResult) {
        int score = 55;
        score += Math.min(parseResult.getRoles().size() * 8, 24);
        score += Math.min(parseResult.getScenes().size() * 8, 16);
        score += Math.min(parseResult.getDialogueCount() * 4, 16);
        score += Math.min(parseResult.getNarrationCount() * 2, 8);
        return Math.min(score, 96);
    }

    private String buildAnalysisSummary(NovelParserUtil.ParseResult parseResult, int confidenceScore) {
        List<String> roles = parseResult.getRoles();
        List<String> scenes = parseResult.getScenes();
        String roleText = roles.isEmpty() ? "未识别到明确角色" : "识别角色：" + String.join("、", roles);
        String sceneText = scenes.isEmpty() ? "未识别到明确场景" : "识别场景：" + String.join("、", scenes);
        return roleText + "；"
                + sceneText + "；"
                + "对白 " + parseResult.getDialogueCount() + " 段，旁白 " + parseResult.getNarrationCount() + " 段；"
                + "当前未配置大模型 API Key，已使用本地规则兜底；结构化匹配置信度 " + confidenceScore + "%。";
    }
}
