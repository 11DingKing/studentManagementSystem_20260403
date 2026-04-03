package com.school.student.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.school.student.annotation.Log;
import com.school.student.entity.Score;
import com.school.student.service.CourseService;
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
 * 成绩控制器
 */
@Controller
@RequestMapping("/score")
@RequiredArgsConstructor
public class ScoreController {
    
    private final ScoreService scoreService;
    private final StudentService studentService;
    private final CourseService courseService;
    
    /**
     * 成绩列表
     */
    @GetMapping("/list")
    public String list(@RequestParam(defaultValue = "1") int page,
                       @RequestParam(defaultValue = "10") int size,
                       @RequestParam(required = false) String keyword,
                       @RequestParam(required = false) String semester,
                       @RequestParam(required = false) Long courseId,
                       Model model) {
        IPage<Score> pageResult = scoreService.pageList(page, size, keyword, semester, courseId);
        model.addAttribute("page", pageResult);
        model.addAttribute("keyword", keyword);
        model.addAttribute("semester", semester);
        model.addAttribute("courseId", courseId);
        model.addAttribute("semesters", scoreService.listAllSemesters());
        model.addAttribute("courses", courseService.listAllForSelect());
        return "score/list";
    }
    
    /**
     * 新增成绩页面
     */
    @GetMapping("/add")
    public String addPage(Model model) {
        model.addAttribute("score", new Score());
        model.addAttribute("students", studentService.listAllForSelect());
        model.addAttribute("courses", courseService.listAllForSelect());
        model.addAttribute("semesters", scoreService.listAllSemesters());
        return "score/form";
    }
    
    /**
     * 编辑成绩页面
     */
    @GetMapping("/edit/{id}")
    public String editPage(@PathVariable Long id, Model model) {
        Score score = scoreService.getByIdWithDetail(id);
        if (score == null) {
            return "redirect:/score/list";
        }
        model.addAttribute("score", score);
        model.addAttribute("students", studentService.listAllForSelect());
        model.addAttribute("courses", courseService.listAllForSelect());
        model.addAttribute("semesters", scoreService.listAllSemesters());
        return "score/form";
    }
    
    /**
     * 保存成绩
     */
    @PostMapping("/save")
    @Log(module = "成绩管理", operation = "新增成绩")
    public String save(@Valid @ModelAttribute Score score,
                       BindingResult result,
                       Model model,
                       RedirectAttributes redirectAttributes) {
        // 校验成绩是否已存在
        if (scoreService.existsScore(score.getStudentId(), score.getCourseId(), 
                score.getSemester(), score.getId())) {
            result.rejectValue("studentId", "duplicate", "该学生本学期此课程成绩已存在");
        }
        
        if (result.hasErrors()) {
            model.addAttribute("students", studentService.listAllForSelect());
            model.addAttribute("courses", courseService.listAllForSelect());
            model.addAttribute("semesters", scoreService.listAllSemesters());
            return "score/form";
        }
        
        if (score.getStatus() == null) {
            score.setStatus(1);
        }
        scoreService.saveScore(score);
        redirectAttributes.addFlashAttribute("message", "保存成功");
        return "redirect:/score/list";
    }
    
    /**
     * 更新成绩
     */
    @PostMapping("/update")
    @Log(module = "成绩管理", operation = "更新成绩")
    public String update(@Valid @ModelAttribute Score score,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        // 校验成绩是否已存在
        if (scoreService.existsScore(score.getStudentId(), score.getCourseId(), 
                score.getSemester(), score.getId())) {
            result.rejectValue("studentId", "duplicate", "该学生本学期此课程成绩已存在");
        }
        
        if (result.hasErrors()) {
            model.addAttribute("students", studentService.listAllForSelect());
            model.addAttribute("courses", courseService.listAllForSelect());
            model.addAttribute("semesters", scoreService.listAllSemesters());
            return "score/form";
        }
        
        scoreService.saveScore(score);
        redirectAttributes.addFlashAttribute("message", "更新成功");
        return "redirect:/score/list";
    }
    
    /**
     * 删除成绩
     */
    @PostMapping("/delete/{id}")
    @Log(module = "成绩管理", operation = "删除成绩")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        scoreService.deleteScore(id);
        redirectAttributes.addFlashAttribute("message", "删除成功");
        return "redirect:/score/list";
    }
    
    /**
     * 学生成绩单
     */
    @GetMapping("/student/{studentId}")
    public String studentScore(@PathVariable Long studentId, Model model) {
        model.addAttribute("student", studentService.getByIdWithClass(studentId));
        model.addAttribute("scores", scoreService.listByStudentId(studentId));
        return "score/transcript";
    }
    
    /**
     * 成绩统计
     */
    @GetMapping("/statistics")
    public String statistics(Model model) {
        model.addAttribute("courseStatistics", scoreService.statisticsByCourse());
        model.addAttribute("scoreDistribution", scoreService.scoreDistribution());
        return "score/statistics";
    }
}
