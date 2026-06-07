package com.example.novelscript.service;

import com.example.novelscript.config.LlmProperties;
import com.example.novelscript.entity.AiScriptResult;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

/**
 * OpenAI-compatible 大模型客户端。
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class OpenAiCompatibleLargeModelClient {

    private static final String SYSTEM_PROMPT = """
            你是专业影视编剧和小说改编助手。请把用户输入的小说文本改编为标准剧本。
            必须完成：角色识别、场景识别、对白拆分、旁白标注、剧本正文生成。
            只返回 JSON，不要返回 Markdown，不要返回代码块。
            JSON 字段必须为：
            roles: 字符串数组；
            scenes: 字符串数组；
            scriptText: 字符串，格式为【场景】、旁白：xxx、角色：xxx；
            analysisSummary: 字符串，说明你如何识别角色、场景、对白和旁白；
            confidenceScore: 0 到 100 的整数；
            dialogueCount: 整数；
            narrationCount: 整数。
            """;

    private final LlmProperties llmProperties;

    private final ObjectMapper objectMapper;

    public boolean isConfigured() {
        return Boolean.TRUE.equals(llmProperties.getEnabled()) && StringUtils.hasText(llmProperties.getApiKey());
    }

    public AiScriptResult generateScript(String novelText) {
        if (!isConfigured()) {
            throw new IllegalStateException("大模型 API Key 未配置");
        }

        Map<String, Object> requestBody = Map.of(
                "model", llmProperties.getModel(),
                "messages", List.of(
                        Map.of("role", "system", "content", SYSTEM_PROMPT),
                        Map.of("role", "user", "content", novelText)
                ),
                "temperature", 0.2,
                "max_tokens", llmProperties.getMaxTokens()
        );

        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(llmProperties.getApiKey());

        HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestBody, headers);

        try {
            String responseBody = restTemplate.postForObject(
                    llmProperties.getApiUrl(),
                    requestEntity,
                    String.class
            );
            return parseResponse(responseBody);
        } catch (Exception e) {
            log.error("大模型 API 调用失败: {}", e.getMessage(), e);
            throw new IllegalStateException("大模型 API 调用失败", e);
        }
    }

    private AiScriptResult parseResponse(String responseBody) {
        try {
            JsonNode rootNode = objectMapper.readTree(responseBody);
            String content = rootNode.path("choices").path(0).path("message").path("content").asText();
            JsonNode contentNode = objectMapper.readTree(extractJson(content));
            return AiScriptResult.builder()
                    .roles(objectMapper.convertValue(
                            contentNode.path("roles"),
                            objectMapper.getTypeFactory().constructCollectionType(List.class, String.class)
                    ))
                    .scenes(objectMapper.convertValue(
                            contentNode.path("scenes"),
                            objectMapper.getTypeFactory().constructCollectionType(List.class, String.class)
                    ))
                    .scriptText(contentNode.path("scriptText").asText())
                    .analysisSummary(contentNode.path("analysisSummary").asText())
                    .engineName(llmProperties.getProvider() + "/" + llmProperties.getModel())
                    .confidenceScore(contentNode.path("confidenceScore").asInt(90))
                    .dialogueCount(contentNode.path("dialogueCount").asInt(0))
                    .narrationCount(contentNode.path("narrationCount").asInt(0))
                    .build();
        } catch (Exception exception) {
            throw new IllegalStateException("大模型返回结果解析失败", exception);
        }
    }

    private String extractJson(String content) {
        if (!StringUtils.hasText(content)) {
            throw new IllegalArgumentException("大模型返回内容为空");
        }
        String trimmedContent = content.trim();
        int startIndex = trimmedContent.indexOf('{');
        int endIndex = trimmedContent.lastIndexOf('}');
        if (startIndex >= 0 && endIndex > startIndex) {
            return trimmedContent.substring(startIndex, endIndex + 1);
        }
        return trimmedContent;
    }
}
