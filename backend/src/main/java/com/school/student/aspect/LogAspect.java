package com.school.student.aspect;

import com.school.student.annotation.Log;
import com.school.student.entity.OperationLog;
import com.school.student.entity.User;
import com.school.student.service.OperationLogService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Arrays;

/**
 * 操作日志切面类
 * 使用AOP技术自动记录系统操作日志
 * 拦截带有 @Log 注解的方法，记录操作信息、执行时间、异常等
 * 
 * @author 开发团队
 * @since 1.0.0
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class LogAspect {
    
    /** 操作日志服务 */
    private final OperationLogService operationLogService;
    
    /**
     * 环绕通知：拦截带有 @Log 注解的方法
     * 记录操作日志，包括用户信息、操作模块、执行时间、异常信息等
     * 
     * @param point 切点对象，包含方法信息和参数
     * @return 方法执行结果
     * @throws Throwable 方法执行异常
     */
    @Around("@annotation(com.school.student.annotation.Log)")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        // 记录开始时间，用于计算执行耗时
        long startTime = System.currentTimeMillis();
        
        // 创建操作日志对象
        OperationLog operationLog = new OperationLog();
        operationLog.setStatus(1); // 默认状态为成功
        
        try {
            // 获取方法签名和注解信息
            MethodSignature signature = (MethodSignature) point.getSignature();
            Log logAnnotation = signature.getMethod().getAnnotation(Log.class);
            // 设置操作模块和操作类型（从注解中获取）
            operationLog.setModule(logAnnotation.module());
            operationLog.setOperation(logAnnotation.operation());
            // 设置方法全路径名
            operationLog.setMethod(signature.getDeclaringTypeName() + "." + signature.getName());
            
            // 获取HTTP请求信息
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                // 获取客户端IP地址
                operationLog.setIp(getClientIp(request));
                
                // 获取当前登录用户信息
                User user = (User) request.getSession().getAttribute("user");
                if (user != null) {
                    operationLog.setUserId(user.getId());
                    operationLog.setUsername(user.getUsername());
                }
                
                // 记录方法参数（限制长度避免过长）
                String params = Arrays.toString(point.getArgs());
                if (params.length() > 500) {
                    params = params.substring(0, 500) + "...";
                }
                operationLog.setParams(params);
            }
            
            // 执行目标方法
            Object result = point.proceed();
            
            return result;
            
        } catch (Exception e) {
            // 方法执行异常，记录错误信息
            operationLog.setStatus(0); // 设置状态为失败
            operationLog.setErrorMsg(e.getMessage());
            log.error("操作异常: {}", e.getMessage());
            throw e; // 继续抛出异常
        } finally {
            // 计算方法执行耗时
            operationLog.setCostTime(System.currentTimeMillis() - startTime);
            // 异步保存日志（不影响主业务流程）
            operationLogService.saveLogAsync(operationLog);
        }
    }
    
    /**
     * 获取客户端真实IP地址
     * 考虑代理和负载均衡的情况，依次检查多个请求头
     * 
     * @param request HTTP请求对象
     * @return 客户端IP地址
     */
    private String getClientIp(HttpServletRequest request) {
        // 优先从 X-Forwarded-For 获取（经过代理时）
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            // 直接连接时从 RemoteAddr 获取
            ip = request.getRemoteAddr();
        }
        // 多个代理时取第一个IP（真实客户端IP）
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
