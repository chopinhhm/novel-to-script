package com.example.novelscript.util;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 小说规则解析工具类。
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class NovelParserUtil {

    private static final Pattern SCENE_PATTERN = Pattern.compile("^【(.+?)】(.*)$");

    private static final Pattern ROLE_DIALOGUE_PATTERN = Pattern.compile("^([^：:]{1,20})[：:](.*)$");

    /**
     * 按固定规则解析小说文本。
     *
     * @param novelText 小说文本
     * @return 解析结果
     */
    public static ParseResult parse(String novelText) {
        Set<String> roles = new LinkedHashSet<>();
        Set<String> scenes = new LinkedHashSet<>();
        List<String> scriptLines = new ArrayList<>();
        int dialogueCount = 0;
        int narrationCount = 0;

        String[] lines = novelText.replace("\r\n", "\n").replace('\r', '\n').split("\n");
        for (String rawLine : lines) {
            String line = rawLine == null ? "" : rawLine.trim();
            if (line.isEmpty()) {
                continue;
            }

            Matcher sceneMatcher = SCENE_PATTERN.matcher(line);
            if (sceneMatcher.matches()) {
                String sceneName = sceneMatcher.group(1).trim();
                String restText = sceneMatcher.group(2).trim();
                scenes.add(sceneName);
                scriptLines.add("【" + sceneName + "】");
                if (!restText.isEmpty()) {
                    scriptLines.add("旁白：" + restText);
                    narrationCount++;
                }
                continue;
            }

            Matcher roleDialogueMatcher = ROLE_DIALOGUE_PATTERN.matcher(line);
            if (roleDialogueMatcher.matches()) {
                String roleName = roleDialogueMatcher.group(1).trim();
                String dialogue = roleDialogueMatcher.group(2).trim();
                if (!roleName.isEmpty()) {
                    roles.add(roleName);
                    scriptLines.add(roleName + "：" + dialogue);
                    dialogueCount++;
                    continue;
                }
            }

            scriptLines.add("旁白：" + line);
            narrationCount++;
        }

        if (scriptLines.isEmpty()) {
            scriptLines.add("旁白：暂无可解析内容");
            narrationCount = 1;
        }

        return new ParseResult(
                new ArrayList<>(roles),
                new ArrayList<>(scenes),
                String.join(System.lineSeparator(), scriptLines),
                dialogueCount,
                narrationCount
        );
    }

    /**
     * 解析结果。
     */
    @Data
    @AllArgsConstructor
    public static class ParseResult {

        private List<String> roles;

        private List<String> scenes;

        private String scriptText;

        private Integer dialogueCount;

        private Integer narrationCount;
    }
}
