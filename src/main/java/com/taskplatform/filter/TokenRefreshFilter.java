package com.taskplatform.filter;


import java.io.IOException;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;
import com.taskplatform.common.constant.RedisConstants;
import com.taskplatform.util.JwtUtils;
import com.taskplatform.util.RedisUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Token自动延长过滤器
 * 每次请求时，如果Token有效，自动延长过期时间
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TokenRefreshFilter extends OncePerRequestFilter {
    
    private final JwtUtils jwtUtils;
    private final RedisUtils redisUtils;
    
    // Token延长阈值：剩余有效期小于30分钟时延长
    private static final long REFRESH_THRESHOLD = 30 * 60 * 1000; // 30分钟
    // 延长后的有效期：24小时
    private static final long NEW_EXPIRATION = 24 * 60 * 60 * 1000;
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                   HttpServletResponse response, 
                                   FilterChain filterChain) throws ServletException, IOException {
        
        // 获取Token
        String token = extractToken(request);
        
        if (StringUtils.hasText(token)) {
            try {
                // 验证Token是否有效
                if (jwtUtils.validateToken(token)) {
                    // 获取Token剩余有效期
                    long remainingTime = jwtUtils.getRemainingTime(token);
                    
                    // 如果剩余有效期小于阈值，自动延长
                    if (remainingTime < REFRESH_THRESHOLD) {
                        refreshToken(token, response);
                    }
                }
            } catch (Exception e) {
                log.debug("Token处理异常: {}", e.getMessage());
            }
        }
        
        filterChain.doFilter(request, response);
    }
    
    /**
     * 刷新Token并设置到响应头
     */
    private void refreshToken(String oldToken, HttpServletResponse response) {
        try {
            // 从旧Token中获取用户信息
            Long userId = jwtUtils.getUserIdFromToken(oldToken);
            String phone = jwtUtils.getPhoneFromToken(oldToken);
            
            if (userId != null && phone != null) {
                // 生成新Token
                String newToken = jwtUtils.generateToken(userId, phone);
                
                // 更新Redis中的Token
                String tokenKey = RedisConstants.LOGIN_TOKEN_KEY + userId;
                redisUtils.set(tokenKey, newToken, NEW_EXPIRATION / 1000);
                
                // 将新Token设置到响应头
                response.setHeader("X-Refresh-Token", newToken);
                
                log.debug("Token自动延长成功 - userId: {}, 旧有效期: {}ms", userId, jwtUtils.getRemainingTime(oldToken));
            }
        } catch (Exception e) {
            log.error("Token自动延长失败", e);
        }
    }
    
    /**
     * 从请求中提取Token
     */
    private String extractToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}