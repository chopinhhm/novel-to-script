package com.example.novelscript.controller;

import com.example.novelscript.config.Result;
import com.example.novelscript.entity.NovelRecord;
import com.example.novelscript.service.ScriptService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * 剧本转换控制器。
 */
@Validated
@Controller
@RequiredArgsConstructor
@RequestMapping("/script")
public class ScriptController {

    private final ScriptService scriptService;

    @PostMapping("/convert")
    public String convert(@RequestParam("novelText") @NotBlank(message = "小说文本不能为空") String novelText) {
        NovelRecord record = scriptService.convertAndSave(novelText);
        return "redirect:/script/result/" + record.getId();
    }

    @ResponseBody
    @PostMapping("/api/convert")
    public Result<NovelRecord> convertApi(@RequestParam("novelText") @NotBlank(message = "小说文本不能为空") String novelText) {
        return Result.success("转换成功", scriptService.convertAndSave(novelText));
    }

    @GetMapping("/result/{id}")
    public String result(@PathVariable("id") Long id, Model model) {
        NovelRecord record = scriptService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("转换记录不存在"));
        model.addAttribute("record", record);
        return "result";
    }

    @GetMapping("/export-page/{id}")
    public String exportPage(@PathVariable("id") Long id, Model model) {
        NovelRecord record = scriptService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("转换记录不存在"));
        model.addAttribute("record", record);
        return "export";
    }

    @GetMapping("/export/{id}/{type}")
    public void export(@PathVariable("id") Long id,
                       @PathVariable("type") String type,
                       HttpServletResponse response) throws IOException {
        NovelRecord record = scriptService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("转换记录不存在"));

        String normalizedType = type == null ? "txt" : type.toLowerCase();
        String fileContent = buildExportContent(record, normalizedType);
        String fileName = "script-" + id + "." + ("md".equals(normalizedType) ? "md" : "txt");

        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.TEXT_PLAIN_VALUE + ";charset=UTF-8");
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"");
        response.getOutputStream().write(fileContent.getBytes(StandardCharsets.UTF_8));
    }

    private String buildExportContent(NovelRecord record, String type) {
        if ("md".equals(type)) {
            return "# 小说剧本转换结果\n\n"
                    + "## 角色\n\n"
                    + emptyDefault(record.getRoles()) + "\n\n"
                    + "## 场景\n\n"
                    + emptyDefault(record.getScenes()) + "\n\n"
                    + "## 剧本正文\n\n```text\n"
                    + record.getScriptText()
                    + "\n```\n";
        }
        return record.getScriptText();
    }

    private String emptyDefault(String text) {
        return text == null || text.isBlank() ? "暂无" : text;
    }
}
