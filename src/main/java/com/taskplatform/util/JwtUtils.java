package com.taskplatform.util;

import com.taskplatform.service.SysParamService;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
public class JwtUtils {

  @Value("${jwt.secret}")
  private String secret;

  @Value("${jwt.token-head}")
  private String tokenHead;

  @Autowired
  private SysParamService sysParamService;

  // 默认30天（秒），如果参数表没有配置则使用此默认值
  private static final Long DEFAULT_EXPIRATION = 2592000L; // 30 * 24 * 60 * 60

  private Long expiration;

  @PostConstruct
  public void init() {
    // 从参数表获取Token有效期
    this.expiration = sysParamService.getLongParam("jwt.expiration", DEFAULT_EXPIRATION) * 1000; // 转换为毫秒
    log.info("JWT Token有效期已加载: {} 毫秒 ({} 天)", expiration, expiration / 1000 / 60 / 60 / 24);
  }

  private Key getSigningKey() {
    return Keys.hmacShaKeyFor(secret.getBytes());
  }

  public String generateToken(Long userId, String phone) {
    // 每次生成token时重新获取有效期，以便支持动态修改
    Long currentExpiration =
        sysParamService.getLongParam("jwt.expiration", DEFAULT_EXPIRATION) * 1000;

    Map<String, Object> claims = new HashMap<>();
    claims.put("userId", userId);
    claims.put("phone", phone);

    String token =
        Jwts.builder().setClaims(claims).setSubject(String.valueOf(userId)).setIssuedAt(new Date())
            .setExpiration(new Date(System.currentTimeMillis() + currentExpiration))
            .signWith(getSigningKey(), SignatureAlgorithm.HS256).compact();

    log.debug("生成Token - userId: {}, 有效期: {} 毫秒", userId, currentExpiration);
    return token;
  }

  public Long getUserIdFromToken(String token) {
    try {
      Claims claims = Jwts.parserBuilder().setSigningKey(getSigningKey()).build()
          .parseClaimsJws(token).getBody();
      return claims.get("userId", Long.class);
    } catch (Exception e) {
      log.error("解析Token失败: {}", e.getMessage());
      return null;
    }
  }

  public String getPhoneFromToken(String token) {
    try {
      Claims claims = Jwts.parserBuilder().setSigningKey(getSigningKey()).build()
          .parseClaimsJws(token).getBody();
      return claims.get("phone", String.class);
    } catch (Exception e) {
      log.error("解析Token失败: {}", e.getMessage());
      return null;
    }
  }

  public boolean validateToken(String token) {
    try {
      // 设置时钟偏移容忍（例如5分钟）
      Jwts.parserBuilder().setSigningKey(getSigningKey()).setAllowedClockSkewSeconds(300) // 允许5分钟的时间偏差
          .build().parseClaimsJws(token);
      return true;
    } catch (SecurityException | MalformedJwtException e) {
      log.error("无效的JWT签名: {}", e.getMessage());
    } catch (ExpiredJwtException e) {
      log.error("JWT已过期: {}", e.getMessage());
    } catch (UnsupportedJwtException e) {
      log.error("不支持的JWT: {}", e.getMessage());
    } catch (IllegalArgumentException e) {
      log.error("JWT字符串为空: {}", e.getMessage());
    }
    return false;
  }

  /**
   * 获取Token剩余有效时间（毫秒）
   */
  public long getRemainingTime(String token) {
    try {
      Claims claims = Jwts.parserBuilder().setSigningKey(getSigningKey()).build()
          .parseClaimsJws(token).getBody();
      Date expiration = claims.getExpiration();
      long remainingTime = expiration.getTime() - System.currentTimeMillis();
      return Math.max(remainingTime, 0);
    } catch (ExpiredJwtException e) {
      return 0;
    } catch (Exception e) {
      log.error("获取Token剩余时间失败", e);
      return 0;
    }
  }

  public String extractToken(String header) {
    if (header != null && header.startsWith(tokenHead)) {
      return header.substring(tokenHead.length()).trim();
    }
    return null;
  }

  public Long getExpiration() {
    // 返回当前有效的有效期（毫秒）
    return sysParamService.getLongParam("jwt.expiration", DEFAULT_EXPIRATION) * 1000;
  }
}
