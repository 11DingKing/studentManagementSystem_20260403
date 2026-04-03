package com.school.student.controller;

import com.school.student.service.ClazzService;
import com.school.student.service.CourseService;
import com.school.student.service.ScoreService;
import com.school.student.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 仪表盘控制器
 */
@Controller
@RequiredArgsConstructor
public class DashboardController {
    
    private final StudentService studentService;
    private final CourseService courseService;
    private final ClazzService clazzService;
    private final ScoreService scoreService;
    
    /**
     * 首页/仪表盘
     */
    @GetMapping({"/", "/dashboard"})
    public String dashboard(Model model) {
        // 统计数据
        model.addAttribute("studentCount", studentService.countTotal());
        model.addAttribute("activeStudentCount", studentService.countActive());
        model.addAttribute("courseCount", courseService.countTotal());
        model.addAttribute("activeCourseCount", courseService.countActive());
        model.addAttribute("classCount", clazzService.count());
        model.addAttribute("scoreCount", scoreService.countTotal());
        
        // 成绩分布
        model.addAttribute("scoreDistribution", scoreService.scoreDistribution());
        
        // 课程成绩统计
        model.addAttribute("courseStatistics", scoreService.statisticsByCourse());
        
        return "dashboard";
    }
}
