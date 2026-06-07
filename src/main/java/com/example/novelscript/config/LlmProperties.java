package com.example.novelscript.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 大模型调用配置。
 */
@Data
@Component
@ConfigurationProperties(prefix = "ai.llm")
public class LlmProperties {

    /**
     * 是否启用大模型调用。
     */
    private Boolean enabled = false;

    /**
     * 大模型 API Key。
     */
    private String apiKey;

    /**
     * 大模型 API 地址。
     */
    private String apiUrl;

    /**
     * 大模型提供方名称（用于 engineName 展示）。
     */
    private String provider = "qwen";

    /**
     * 使用的模型名称。
     */
    private String model = "qwen-plus";

    /**
     * 最大生成 Token 数。
     */
    private Integer maxTokens = 2000;
}
