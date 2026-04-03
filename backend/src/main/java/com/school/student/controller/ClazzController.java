package com.school.student.controller;

import com.school.student.annotation.Log;
import com.school.student.entity.Clazz;
import com.school.student.service.ClazzService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 班级控制器
 */
@Controller
@RequestMapping("/class")
@RequiredArgsConstructor
public class ClazzController {
    
    private final ClazzService clazzService;
    
    /**
     * 班级列表
     */
    @GetMapping("/list")
    public String list(Model model) {
        model.addAttribute("classes", clazzService.listWithStudentCount());
        return "class/list";
    }
    
    /**
     * 新增班级页面
     */
    @GetMapping("/add")
    public String addPage(Model model) {
        model.addAttribute("clazz", new Clazz());
        return "class/form";
    }
    
    /**
     * 编辑班级页面
     */
    @GetMapping("/edit/{id}")
    public String editPage(@PathVariable Long id, Model model) {
        Clazz clazz = clazzService.getById(id);
        if (clazz == null) {
            return "redirect:/class/list";
        }
        model.addAttribute("clazz", clazz);
        return "class/form";
    }
    
    /**
     * 保存班级
     */
    @PostMapping("/save")
    @Log(module = "班级管理", operation = "新增班级")
    public String save(@Valid @ModelAttribute Clazz clazz,
                       BindingResult result,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        // 校验班级名称唯一性
        if (clazzService.existsByClassName(clazz.getClassName(), clazz.getId())) {
            result.rejectValue("className", "duplicate", "班级名称已存在");
        }
        
        if (result.hasErrors()) {
            return "class/form";
        }
        
        clazzService.saveClazz(clazz);
        redirectAttributes.addFlashAttribute("message", "保存成功");
        return "redirect:/class/list";
    }
    
    /**
     * 更新班级
     */
    @PostMapping("/update")
    @Log(module = "班级管理", operation = "更新班级")
    public String update(@Valid @ModelAttribute Clazz clazz,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        // 校验班级名称唯一性
        if (clazzService.existsByClassName(clazz.getClassName(), clazz.getId())) {
            result.rejectValue("className", "duplicate", "班级名称已存在");
        }
        
        if (result.hasErrors()) {
            return "class/form";
        }
        
        clazzService.saveClazz(clazz);
        redirectAttributes.addFlashAttribute("message", "更新成功");
        return "redirect:/class/list";
    }
    
    /**
     * 删除班级
     */
    @PostMapping("/delete/{id}")
    @Log(module = "班级管理", operation = "删除班级")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        clazzService.deleteClazz(id);
        redirectAttributes.addFlashAttribute("message", "删除成功");
        return "redirect:/class/list";
    }
}
