package com.school.student.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 全局异常处理器
 */
@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {
    
    /**
     * 处理业务异常
     */
    @ExceptionHandler(BusinessException.class)
    public String handleBusinessException(BusinessException e, 
                                          HttpServletRequest request,
                                          RedirectAttributes redirectAttributes) {
        log.warn("业务异常: {}", e.getMessage());
        redirectAttributes.addFlashAttribute("error", e.getMessage());
        
        String referer = request.getHeader("Referer");
        if (referer != null && !referer.isEmpty()) {
            return "redirect:" + referer;
        }
        return "redirect:/";
    }
    
    /**
     * 处理通用异常
     */
    @ExceptionHandler(Exception.class)
    public String handleException(Exception e, Model model) {
        log.error("系统异常: ", e);
        model.addAttribute("error", "系统异常，请稍后重试");
        model.addAttribute("message", e.getMessage());
        return "error";
    }
}
