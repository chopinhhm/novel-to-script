package com.example.novelscript.service;

import com.example.novelscript.entity.AiScriptResult;

/**
 * AI 剧本生成引擎接口。
 */
public interface AiScriptEngine {

    /**
     * 分析小说文本并生成剧本。
     *
     * @param novelText 小说文本
     * @return AI 分析与转换结果
     */
    AiScriptResult generateScript(String novelText);
}
