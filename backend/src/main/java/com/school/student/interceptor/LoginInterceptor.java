package com.school.student.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 登录拦截器
 * 拦截需要登录才能访问的请求，验证用户登录状态
 * 未登录用户将被重定向到登录页面
 * 
 * @author 开发团队
 * @since 1.0.0
 */
@Component
public class LoginInterceptor implements HandlerInterceptor {
    
    /**
     * 请求处理前的拦截方法
     * 检查用户是否已登录，未登录则重定向到登录页
     * 
     * @param request HTTP请求对象
     * @param response HTTP响应对象
     * @param handler 处理器对象
     * @return true-继续执行后续流程，false-中断请求
     * @throws Exception 异常
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 获取当前会话
        HttpSession session = request.getSession();
        // 从会话中获取用户信息
        Object user = session.getAttribute("user");
        
        // 用户未登录
        if (user == null) {
            // 重定向到登录页面
            response.sendRedirect("/login");
            return false; // 中断请求
        }
        
        // 用户已登录，继续执行
        return true;
    }
}
