package com.taskplatform.aspect;

import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import com.alibaba.fastjson.JSON;

import lombok.extern.slf4j.Slf4j;

/**
 * 接口调用日志切面
 * 用于打印每个接口的请求路径和入参
 */
@Slf4j
@Aspect
@Component
public class ApiLogAspect {
    
    /**
     * 切点：所有controller包下的所有方法
     */
    @Pointcut("execution(* com.taskplatform.controller..*.*(..))")
    public void apiPointcut() {}
    
    /**
     * 前置通知：记录请求开始
     */
    @Before("apiPointcut()")
    public void doBefore(JoinPoint joinPoint) {
        // 获取请求对象
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return;
        }
        
        HttpServletRequest request = attributes.getRequest();
        
        // 获取类名和方法名
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        
        // 获取请求路径
        String uri = request.getRequestURI();
        String method = request.getMethod();
        
        // 获取请求参数
        Map<String, Object> params = getRequestParams(request, joinPoint);
        
        // 打印请求日志
        log.info("========== API请求开始 ==========");
        log.info("接口: {}.{}()", className, methodName);
        log.info("请求方式: {} {}", method, uri);
        log.info("请求参数: {}", JSON.toJSONString(params));
        log.info("客户端IP: {}", getClientIp(request));
        log.info("=================================");
    }
    
    /**
     * 后置通知：记录请求结束
     */
    @AfterReturning(pointcut = "apiPointcut()", returning = "result")
    public void doAfterReturning(JoinPoint joinPoint, Object result) {
        // 获取类名和方法名
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        
        log.info("========== API请求结束 ==========");
        log.info("接口: {}.{}() 执行完成", className, methodName);
        log.info("返回结果: {}", JSON.toJSONString(result));
        log.info("=================================");
    }
    
    /**
     * 异常通知：记录异常信息
     */
    @AfterThrowing(pointcut = "apiPointcut()", throwing = "ex")
    public void doAfterThrowing(JoinPoint joinPoint, Exception ex) {
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        
        log.error("========== API请求异常 ==========");
        log.error("接口: {}.{}() 执行异常", className, methodName);
        log.error("异常信息: {}", ex.getMessage());
        log.error("异常详情: ", ex);
        log.error("=================================");
    }
    
    /**
     * 获取请求参数（包含路径参数、请求参数、请求体）
     */
    private Map<String, Object> getRequestParams(HttpServletRequest request, JoinPoint joinPoint) {
        Map<String, Object> params = new HashMap<>();
        
        // 1. 获取路径参数和请求参数
        Enumeration<String> parameterNames = request.getParameterNames();
        while (parameterNames.hasMoreElements()) {
            String paramName = parameterNames.nextElement();
            String[] paramValues = request.getParameterValues(paramName);
            if (paramValues != null && paramValues.length > 0) {
                params.put(paramName, paramValues.length == 1 ? paramValues[0] : paramValues);
            }
        }
        
        // 2. 获取请求体参数（从切面参数中获取）
        Object[] args = joinPoint.getArgs();
        if (args != null && args.length > 0) {
            for (int i = 0; i < args.length; i++) {
                Object arg = args[i];
                // 忽略 HttpServletRequest、HttpServletResponse、MultipartFile 等特殊对象
                if (arg instanceof HttpServletRequest || 
                    arg instanceof HttpServletResponse ||
                    arg instanceof MultipartFile) {
                    continue;
                }
                // 如果参数是基本类型或简单对象，添加到参数中
                if (arg != null) {
                    params.put("body", arg);
                    break; // 通常只有一个body参数
                }
            }
        }
        
        return params;
    }
    
    /**
     * 获取客户端真实IP
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 多个代理的情况，取第一个IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}