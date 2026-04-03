package com.school.student.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.school.student.annotation.Log;
import com.school.student.entity.User;
import com.school.student.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 用户控制器
 */
@Controller
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {
    
    private final UserService userService;
    
    /**
     * 用户列表
     */
    @GetMapping("/list")
    public String list(@RequestParam(defaultValue = "1") int page,
                       @RequestParam(defaultValue = "10") int size,
                       @RequestParam(required = false) String keyword,
                       Model model) {
        IPage<User> pageResult = userService.pageList(page, size, keyword);
        model.addAttribute("page", pageResult);
        model.addAttribute("keyword", keyword);
        return "user/list";
    }
    
    /**
     * 新增用户页面
     */
    @GetMapping("/add")
    public String addPage(Model model, @SessionAttribute("user") User currentUser) {
        // 只有管理员可以创建用户
        if (currentUser.getRole() != 0) {
            return "redirect:/user/list";
        }
        model.addAttribute("user", new User());
        return "user/form";
    }
    
    /**
     * 编辑用户页面
     */
    @GetMapping("/edit/{id}")
    public String editPage(@PathVariable Long id, Model model, @SessionAttribute("user") User currentUser) {
        User user = userService.getById(id);
        if (user == null) {
            return "redirect:/user/list";
        }
        
        // 只有管理员可以编辑用户
        if (currentUser.getRole() != 0) {
            return "redirect:/user/list";
        }
        
        model.addAttribute("user", user);
        return "user/form";
    }
    
    /**
     * 保存用户
     */
    @PostMapping("/save")
    @Log(module = "用户管理", operation = "新增用户")
    public String save(@Valid @ModelAttribute User user,
                       BindingResult result,
                       Model model,
                       RedirectAttributes redirectAttributes,
                       @SessionAttribute("user") User currentUser) {
        // 权限验证：只有管理员可以创建用户
        if (currentUser.getRole() != 0) {
            redirectAttributes.addFlashAttribute("error", "权限不足：只有管理员可以创建用户");
            return "redirect:/user/list";
        }
        
        // 校验用户名唯一性
        if (userService.existsByUsername(user.getUsername(), user.getId())) {
            result.rejectValue("username", "duplicate", "用户名已存在");
        }
        
        if (result.hasErrors()) {
            return "user/form";
        }
        
        userService.saveUser(user);
        redirectAttributes.addFlashAttribute("message", "保存成功");
        return "redirect:/user/list";
    }
    
    /**
     * 更新用户
     */
    @PostMapping("/update")
    @Log(module = "用户管理", operation = "更新用户")
    public String update(@Valid @ModelAttribute User user,
                         BindingResult result,
                         Model model,
                         RedirectAttributes redirectAttributes,
                         @SessionAttribute("user") User currentUser) {
        // 获取原用户信息
        User existingUser = userService.getById(user.getId());
        if (existingUser == null) {
            redirectAttributes.addFlashAttribute("error", "用户不存在");
            return "redirect:/user/list";
        }
        
        // 权限验证：只有管理员可以修改用户
        if (currentUser.getRole() != 0) {
            redirectAttributes.addFlashAttribute("error", "权限不足：只有管理员可以修改用户");
            return "redirect:/user/list";
        }
        
        // 权限验证：不能修改自己的角色
        if (currentUser.getId().equals(user.getId()) && !currentUser.getRole().equals(user.getRole())) {
            redirectAttributes.addFlashAttribute("error", "不能修改自己的角色");
            return "redirect:/user/list";
        }
        
        // 校验用户名唯一性
        if (userService.existsByUsername(user.getUsername(), user.getId())) {
            result.rejectValue("username", "duplicate", "用户名已存在");
        }
        
        if (result.hasErrors()) {
            return "user/form";
        }
        
        userService.updateUser(user);
        redirectAttributes.addFlashAttribute("message", "更新成功");
        return "redirect:/user/list";
    }
    
    /**
     * 删除用户
     */
    @PostMapping("/delete/{id}")
    @Log(module = "用户管理", operation = "删除用户")
    public String delete(@PathVariable Long id, 
                        RedirectAttributes redirectAttributes,
                        @SessionAttribute("user") User currentUser) {
        // 获取要删除的用户信息
        User userToDelete = userService.getById(id);
        if (userToDelete == null) {
            redirectAttributes.addFlashAttribute("error", "用户不存在");
            return "redirect:/user/list";
        }
        
        // 权限验证：只有管理员可以删除用户
        if (currentUser.getRole() != 0) {
            redirectAttributes.addFlashAttribute("error", "权限不足：只有管理员可以删除用户");
            return "redirect:/user/list";
        }
        
        // 不能删除自己
        if (currentUser.getId().equals(id)) {
            redirectAttributes.addFlashAttribute("error", "不能删除自己的账号");
            return "redirect:/user/list";
        }
        
        userService.removeById(id);
        redirectAttributes.addFlashAttribute("message", "删除成功");
        return "redirect:/user/list";
    }
}
