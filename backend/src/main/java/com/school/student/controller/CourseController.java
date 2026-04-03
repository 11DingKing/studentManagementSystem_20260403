package com.school.student.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.school.student.annotation.Log;
import com.school.student.entity.Course;
import com.school.student.service.CourseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 课程控制器
 */
@Controller
@RequestMapping("/course")
@RequiredArgsConstructor
public class CourseController {
    
    private final CourseService courseService;
    
    /**
     * 课程列表
     */
    @GetMapping("/list")
    public String list(@RequestParam(defaultValue = "1") int page,
                       @RequestParam(defaultValue = "10") int size,
                       @RequestParam(required = false) String keyword,
                       @RequestParam(required = false) Integer courseType,
                       Model model) {
        IPage<Course> pageResult = courseService.pageList(page, size, keyword, courseType);
        model.addAttribute("page", pageResult);
        model.addAttribute("keyword", keyword);
        model.addAttribute("courseType", courseType);
        return "course/list";
    }
    
    /**
     * 新增课程页面
     */
    @GetMapping("/add")
    public String addPage(Model model) {
        model.addAttribute("course", new Course());
        return "course/form";
    }
    
    /**
     * 编辑课程页面
     */
    @GetMapping("/edit/{id}")
    public String editPage(@PathVariable Long id, Model model) {
        Course course = courseService.getById(id);
        if (course == null) {
            return "redirect:/course/list";
        }
        model.addAttribute("course", course);
        return "course/form";
    }
    
    /**
     * 保存课程
     */
    @PostMapping("/save")
    @Log(module = "课程管理", operation = "新增课程")
    public String save(@Valid @ModelAttribute Course course,
                       BindingResult result,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        // 校验课程编号唯一性
        if (courseService.existsByCourseCode(course.getCourseCode(), course.getId())) {
            result.rejectValue("courseCode", "duplicate", "课程编号已存在");
        }
        
        if (result.hasErrors()) {
            return "course/form";
        }
        
        courseService.saveCourse(course);
        redirectAttributes.addFlashAttribute("message", "保存成功");
        return "redirect:/course/list";
    }
    
    /**
     * 更新课程
     */
    @PostMapping("/update")
    @Log(module = "课程管理", operation = "更新课程")
    public String update(@Valid @ModelAttribute Course course,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        // 校验课程编号唯一性
        if (courseService.existsByCourseCode(course.getCourseCode(), course.getId())) {
            result.rejectValue("courseCode", "duplicate", "课程编号已存在");
        }
        
        if (result.hasErrors()) {
            return "course/form";
        }
        
        courseService.saveCourse(course);
        redirectAttributes.addFlashAttribute("message", "更新成功");
        return "redirect:/course/list";
    }
    
    /**
     * 删除课程
     */
    @PostMapping("/delete/{id}")
    @Log(module = "课程管理", operation = "删除课程")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        courseService.deleteCourse(id);
        redirectAttributes.addFlashAttribute("message", "删除成功");
        return "redirect:/course/list";
    }
}
