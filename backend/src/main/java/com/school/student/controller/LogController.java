package com.school.student.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.school.student.entity.OperationLog;
import com.school.student.service.OperationLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 日志控制器
 */
@Controller
@RequestMapping("/log")
@RequiredArgsConstructor
public class LogController {
    
    private final OperationLogService operationLogService;
    
    /**
     * 操作日志列表
     */
    @GetMapping("/list")
    public String list(@RequestParam(defaultValue = "1") int page,
                       @RequestParam(defaultValue = "20") int size,
                       @RequestParam(required = false) String module,
                       @RequestParam(required = false) String keyword,
                       Model model) {
        IPage<OperationLog> pageResult = operationLogService.pageList(page, size, module, keyword);
        model.addAttribute("page", pageResult);
        model.addAttribute("module", module);
        model.addAttribute("keyword", keyword);
        return "log/list";
    }
}
