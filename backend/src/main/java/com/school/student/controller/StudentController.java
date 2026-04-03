package com.school.student.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.school.student.annotation.Log;
import com.school.student.entity.Student;
import com.school.student.service.ClazzService;
import com.school.student.service.ScoreService;
import com.school.student.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 学生控制器
 * 处理学生管理相关的HTTP请求
 * 提供学生的增删改查、详情查看等功能
 * 
 * @author 开发团队
 * @since 1.0.0
 */
@Controller
@RequestMapping("/student")
@RequiredArgsConstructor
public class StudentController {
    
    // 依赖注入：学生服务
    private final StudentService studentService;
    // 依赖注入：班级服务
    private final ClazzService clazzService;
    // 依赖注入：成绩服务
    private final ScoreService scoreService;
    
    /**
     * 学生列表页面
     * 支持分页、关键词搜索、班级筛选、状态筛选
     * 
     * @param page 页码，默认第1页
     * @param size 每页大小，默认10条
     * @param keyword 搜索关键词（学号或姓名）
     * @param classId 班级ID筛选
     * @param status 状态筛选
     * @param model 视图模型
     * @return 学生列表页面模板
     */
    @GetMapping("/list")
    public String list(@RequestParam(defaultValue = "1") int page,
                       @RequestParam(defaultValue = "10") int size,
                       @RequestParam(required = false) String keyword,
                       @RequestParam(required = false) Long classId,
                       @RequestParam(required = false) Integer status,
                       Model model) {
        // 调用服务层分页查询
        IPage<Student> pageResult = studentService.pageList(page, size, keyword, classId, status);
        // 将查询结果和查询条件添加到模型中
        model.addAttribute("page", pageResult);
        model.addAttribute("keyword", keyword);
        model.addAttribute("classId", classId);
        model.addAttribute("status", status);
        // 查询所有班级用于筛选下拉框
        model.addAttribute("classes", clazzService.listAll());
        return "student/list";
    }
    
    /**
     * 新增学生页面
     * 显示学生信息录入表单
     * 
     * @param model 视图模型
     * @return 学生表单页面模板
     */
    @GetMapping("/add")
    public String addPage(Model model) {
        // 创建空的学生对象用于表单绑定
        model.addAttribute("student", new Student());
        // 查询所有班级用于下拉选择
        model.addAttribute("classes", clazzService.listAll());
        return "student/form";
    }
    
    /**
     * 编辑学生页面
     * 显示学生信息编辑表单，表单中填充现有数据
     * 
     * @param id 学生ID
     * @param model 视图模型
     * @return 学生表单页面模板，如果学生不存在则重定向到列表页
     */
    @GetMapping("/edit/{id}")
    public String editPage(@PathVariable Long id, Model model) {
        // 查询学生信息（含班级信息）
        Student student = studentService.getByIdWithClass(id);
        if (student == null) {
            // 学生不存在，重定向到列表页
            return "redirect:/student/list";
        }
        // 将学生对象添加到模型中用于表单回显
        model.addAttribute("student", student);
        // 查询所有班级用于下拉选择
        model.addAttribute("classes", clazzService.listAll());
        return "student/form";
    }
    
    /**
     * 保存学生信息（新增）
     * 处理新增学生表单提交，包含数据校验
     * 
     * @param student 学生对象（表单绑定）
     * @param result 校验结果
     * @param model 视图模型
     * @param redirectAttributes 重定向属性
     * @return 保存成功重定向到列表页，失败返回表单页
     */
    @PostMapping("/save")
    @Log(module = "学生管理", operation = "新增学生")
    public String save(@Valid @ModelAttribute Student student,
                       BindingResult result,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        // 校验学号唯一性
        if (studentService.existsByStudentNo(student.getStudentNo(), student.getId())) {
            result.rejectValue("studentNo", "duplicate", "学号已存在");
        }
        
        // 如果有校验错误，返回表单页面
        if (result.hasErrors()) {
            model.addAttribute("classes", clazzService.listAll());
            return "student/form";
        }
        
        // 保存学生信息
        studentService.saveStudent(student);
        // 添加成功提示消息
        redirectAttributes.addFlashAttribute("message", "保存成功");
        return "redirect:/student/list";
    }
    
    /**
     * 更新学生信息
     * 处理编辑学生表单提交，包含数据校验
     * 
     * @param student 学生对象（表单绑定）
     * @param result 校验结果
     * @param model 视图模型
     * @param redirectAttributes 重定向属性
     * @return 更新成功重定向到列表页，失败返回表单页
     */
    @PostMapping("/update")
    @Log(module = "学生管理", operation = "更新学生")
    public String update(@Valid @ModelAttribute Student student,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        // 校验学号唯一性（排除当前记录）
        if (studentService.existsByStudentNo(student.getStudentNo(), student.getId())) {
            result.rejectValue("studentNo", "duplicate", "学号已存在");
        }
        
        // 如果有校验错误，返回表单页面
        if (result.hasErrors()) {
            model.addAttribute("classes", clazzService.listAll());
            return "student/form";
        }
        
        // 更新学生信息
        studentService.saveStudent(student);
        // 添加成功提示消息
        redirectAttributes.addFlashAttribute("message", "更新成功");
        return "redirect:/student/list";
    }
    
    /**
     * 删除学生
     * 处理删除学生请求
     * 
     * @param id 学生ID
     * @param redirectAttributes 重定向属性
     * @return 重定向到列表页
     */
    @PostMapping("/delete/{id}")
    @Log(module = "学生管理", operation = "删除学生")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        // 删除学生
        studentService.deleteStudent(id);
        // 添加成功提示消息
        redirectAttributes.addFlashAttribute("message", "删除成功");
        return "redirect:/student/list";
    }
    
    /**
     * 学生详情页面
     * 显示学生的详细信息和成绩列表
     * 
     * @param id 学生ID
     * @param model 视图模型
     * @return 学生详情页面模板，如果学生不存在则重定向到列表页
     */
    @GetMapping("/detail/{id}")
    public String detail(@PathVariable Long id, Model model) {
        // 查询学生信息（含班级信息）
        Student student = studentService.getByIdWithClass(id);
        if (student == null) {
            // 学生不存在，重定向到列表页
            return "redirect:/student/list";
        }
        // 将学生信息添加到模型
        model.addAttribute("student", student);
        // 查询该学生的所有成绩
        model.addAttribute("scores", scoreService.listByStudentId(id));
        return "student/detail";
    }
}
