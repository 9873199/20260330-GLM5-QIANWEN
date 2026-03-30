package com.taskplatform.filter;

import com.taskplatform.util.JwtUtils;
import com.taskplatform.util.RedisUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtils jwtUtils;
    private final RedisUtils redisUtils;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        
        String path = request.getRequestURI();
        log.info("========== JwtAuthenticationFilter ==========");
        log.info("请求路径: {}", path);
        
        // 放行登录和注册接口
        if (path.contains("/auth/")) {
            log.info("认证接口，放行");
            chain.doFilter(request, response);
            return;
        }
        
        String token = extractToken(request);
        log.info("提取的token: {}", token);
        
        if (token == null) {
            log.warn("没有找到token");
            chain.doFilter(request, response);
            return;
        }
        
        // 验证 Token
        boolean isValid = jwtUtils.validateToken(token);
        log.info("Token是否有效: {}", isValid);
        
        if (!isValid) {
            log.warn("Token无效");
            chain.doFilter(request, response);
            return;
        }
        
        Long userId = jwtUtils.getUserIdFromToken(token);
        log.info("用户ID: {}", userId);
        
        if (userId == null) {
            log.warn("无法从token中获取用户ID");
            chain.doFilter(request, response);
            return;
        }
        
        String redisToken = redisUtils.get("login:token:" + userId);
        log.info("Redis中的token: {}", redisToken);
        
        // 验证 Redis 中的 Token 是否一致
        if (token.equals(redisToken)) {
            // 创建认证信息
            UserDetails userDetails = new User(userId.toString(), "", new ArrayList<>());
            UsernamePasswordAuthenticationToken authentication = 
                new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
            SecurityContextHolder.getContext().setAuthentication(authentication);
            log.info("✅ 认证成功，用户 {} 已认证", userId);
        } else {
            log.warn("❌ Redis中的token不匹配");
            log.warn("请求token: {}", token);
            log.warn("Redis token: {}", redisToken);
        }
        
        chain.doFilter(request, response);
    }

    private String extractToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        log.info("Authorization header: {}", bearerToken);
        
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}