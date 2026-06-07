package com.example.novelscript.config;

import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;

/**
 * 全局异常处理，兼容页面请求和接口请求。
 */
@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    @ResponseBody
    @ExceptionHandler({
            MethodArgumentNotValidException.class,
            BindException.class,
            ConstraintViolationException.class
    })
    public ResponseEntity<Result<Void>> handleValidationException(Exception exception) {
        log.warn("参数校验失败：{}", exception.getMessage());
        return ResponseEntity.badRequest().body(Result.fail(400, "参数校验失败，请检查输入内容"));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ModelAndView handleIllegalArgumentException(IllegalArgumentException exception, Model model) {
        log.warn("业务参数异常：{}", exception.getMessage());
        ModelAndView modelAndView = new ModelAndView("input");
        modelAndView.addObject("errorMessage", exception.getMessage());
        modelAndView.addObject("sampleText", defaultSampleText());
        return modelAndView;
    }

    @ResponseBody
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<Void>> handleException(Exception exception) {
        log.error("系统异常", exception);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Result.fail("系统繁忙，请稍后重试"));
    }

    private String defaultSampleText() {
        return "【夜晚的雨巷】\n林月：你终于来了。\n陈川：路上耽搁了一会儿。\n雨水顺着屋檐落下，两人站在昏黄的路灯下。";
    }
}
