package com.example.novelscript.controller;

import com.example.novelscript.service.ScriptService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 首页与通用页面控制器。
 */
@Controller
@RequiredArgsConstructor
public class IndexController {

    private final ScriptService scriptService;

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("records", scriptService.listRecentRecords());
        return "index";
    }

    @GetMapping("/input")
    public String input(Model model) {
        model.addAttribute("sampleText", sampleText());
        return "input";
    }

    @GetMapping("/history")
    public String history(Model model) {
        model.addAttribute("records", scriptService.listRecentRecords());
        return "history";
    }

    private String sampleText() {
        return "【夜晚的雨巷】\n林月：你终于来了。\n陈川：路上耽搁了一会儿。\n雨水顺着屋檐落下，两人站在昏黄的路灯下。\n【老茶馆】\n老板：二位要喝点什么？\n林月：一壶热茶。";
    }
}
