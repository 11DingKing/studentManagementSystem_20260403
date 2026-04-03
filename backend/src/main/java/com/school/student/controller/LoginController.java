package com.school.student.controller;

import com.school.student.annotation.Log;
import com.school.student.entity.User;
import com.school.student.service.UserService;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 登录控制器
 */
@Controller
@RequiredArgsConstructor
public class LoginController {
    
    private final UserService userService;
    
    /**
     * 登录页面
     */
    @GetMapping("/login")
    public String loginPage(HttpSession session) {
        // 已登录则跳转首页
        if (session.getAttribute("user") != null) {
            return "redirect:/";
        }
        return "login";
    }
    
    /**
     * 执行登录
     */
    @PostMapping("/login")
    @Log(module = "系统", operation = "用户登录")
    public String doLogin(@RequestParam String username,
                          @RequestParam String password,
                          HttpSession session,
                          RedirectAttributes redirectAttributes) {
        User user = userService.login(username, password);
        if (user == null) {
            redirectAttributes.addFlashAttribute("error", "用户名或密码错误");
            return "redirect:/login";
        }
        
        session.setAttribute("user", user);
        return "redirect:/";
    }
    
    /**
     * 退出登录
     */
    @GetMapping("/logout")
    @Log(module = "系统", operation = "用户退出")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
