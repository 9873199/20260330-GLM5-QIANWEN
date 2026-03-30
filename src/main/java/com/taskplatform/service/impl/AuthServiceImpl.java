package com.taskplatform.service.impl;

import java.time.LocalDateTime;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.taskplatform.common.constant.RedisConstants;
import com.taskplatform.dto.LoginRequest;
import com.taskplatform.dto.RegisterRequest;
import com.taskplatform.dto.ResetPasswordRequest;
import com.taskplatform.dto.SendSmsRequest;
import com.taskplatform.entity.User;
import com.taskplatform.exception.BusinessException;
import com.taskplatform.mapper.UserMapper;
import com.taskplatform.service.AuthService;
import com.taskplatform.service.SmsService;
import com.taskplatform.service.SysParamService;
import com.taskplatform.util.JwtUtils;
import com.taskplatform.util.RedisUtils;
import com.taskplatform.vo.LoginVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

  private final UserMapper userMapper;
  private final JwtUtils jwtUtils;
  private final RedisUtils redisUtils;
  private final BCryptPasswordEncoder passwordEncoder;
  private final SmsService smsService;
  private final SysParamService sysParamService;

  @Override
  public void sendSms(SendSmsRequest request) {
      String phone = request.getPhone();
      Integer type = request.getType();
      
      // 如果是注册类型，校验手机号是否已注册
      if (type == 1) {
          Long count = userMapper.selectCount(new LambdaQueryWrapper<User>()
                  .eq(User::getPhone, phone));
          if (count > 0) {
              throw new BusinessException("该手机号已注册，请直接登录");
          }
      }
      
      smsService.sendVerificationCode(phone, type);
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public LoginVO register(RegisterRequest request) {
    String phone = request.getPhone();

    // 1. 验证手机号是否已注册
    Long count = userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getPhone, phone));
    if (count > 0) {
      throw new BusinessException("手机号已注册");
    }

    // 2. 验证短信验证码
    boolean verified = smsService.verifyCode(phone, request.getSmsCode(), 1);
    if (!verified) {
      throw new BusinessException("验证码错误或已过期");
    }

    // 3. 创建新用户
    User user = new User();
    user.setPhone(phone);
    user.setPassword(passwordEncoder.encode(request.getPassword()));
    user.setNickname(
        request.getNickname() != null ? request.getNickname() : "用户" + phone.substring(7));
    user.setGender(request.getGender());
    user.setAvatar(request.getAvatar());  // 设置头像
    user.setStatus(1);
    user.setLastLoginTime(LocalDateTime.now());
    userMapper.insert(user);

    // 4. 标记验证码为已使用
    smsService.markCodeUsed(phone, request.getSmsCode());

    // 5. 生成 JWT Token
    String token = jwtUtils.generateToken(user.getId(), user.getPhone());

    // 6. 从参数表获取Token有效期（秒）
    Long tokenExpireSeconds = sysParamService.getLongParam("jwt.expiration", 2592000L);

    // 7. 保存 Token 到 Redis
    String tokenKey = RedisConstants.LOGIN_TOKEN_KEY + user.getId();
    redisUtils.set(tokenKey, token, tokenExpireSeconds);

    log.info("用户注册并自动登录成功 - userId: {}, phone: {}, Token有效期: {} 秒", user.getId(), phone,
        tokenExpireSeconds);

    return LoginVO.builder().userId(user.getId()).phone(user.getPhone())
        .nickname(user.getNickname()).avatar(user.getAvatar()).token(token)
        .expireTime(tokenExpireSeconds * 1000).build();
  }

  @Override
  public LoginVO login(LoginRequest request) {
    // 参数校验
    if (request == null) {
      throw new BusinessException("请求参数不能为空");
    }

    String phone = request.getPhone();
    if (!StringUtils.hasText(phone)) {
      throw new BusinessException("用户名不能为空");
    }

    // 1. 查询用户是否存在
    User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getPhone, phone));
    if (user == null) {
      throw new BusinessException("用户不存在");
    }

    // 2. 检查用户类型是否匹配
    Integer requestUserType = request.getUserType();
    if (requestUserType != null && !requestUserType.equals(user.getUserType())) {
      String expectedType = requestUserType == 1 ? "前台用户" : "后台管理用户";
      throw new BusinessException("用户类型不匹配，请使用" + expectedType + "入口登录");
    }

    // 3. 检查用户状态
    if (user.getStatus() != 1) {
      throw new BusinessException("账号已被禁用");
    }

    // 3. 根据登录类型验证（修复空指针问题）
    Integer loginType = request.getLoginType();

    if (loginType == null) {
      // 兼容旧版本：如果没传loginType，根据参数判断
      if (StringUtils.hasText(request.getSmsCode())) {
        // 有验证码，走验证码登录
        validateSmsCodeLogin(phone, request.getSmsCode(), user);
        loginType = 2;
      } else if (StringUtils.hasText(request.getPassword())) {
        // 有密码，走密码登录
        validatePasswordLogin(request.getPassword(), user);
        loginType = 1;
      } else {
        throw new BusinessException("请提供密码或验证码");
      }
    } else if (loginType == 1) {
      // 密码登录
      validatePasswordLogin(request.getPassword(), user);
    } else if (loginType == 2) {
      // 验证码登录
      validateSmsCodeLogin(phone, request.getSmsCode(), user);
    } else {
      throw new BusinessException("无效的登录类型");
    }

    // 4. 生成 Token
    String token = jwtUtils.generateToken(user.getId(), user.getPhone());

    // 5. 更新最后登录时间
    user.setLastLoginTime(LocalDateTime.now());
    userMapper.updateById(user);

    // 6. 从参数表获取Token有效期（秒）
    Long tokenExpireSeconds = sysParamService.getLongParam("jwt.expiration", 2592000L);

    // 7. 保存 Token 到 Redis
    String tokenKey = RedisConstants.LOGIN_TOKEN_KEY + user.getId();
    redisUtils.set(tokenKey, token, tokenExpireSeconds);

    log.info("用户登录成功 - userId: {}, phone: {}, 登录类型: {}, Token有效期: {} 秒", user.getId(), phone,
        loginType == 1 ? "密码" : "验证码", tokenExpireSeconds);

    return LoginVO.builder().userId(user.getId()).phone(user.getPhone())
        .nickname(user.getNickname()).avatar(user.getAvatar()).token(token)
        .expireTime(tokenExpireSeconds * 1000).build();
  }

  /**
   * 验证密码登录
   */
  private void validatePasswordLogin(String password, User user) {
    if (!StringUtils.hasText(password)) {
      throw new BusinessException("密码不能为空");
    }
    if (!passwordEncoder.matches(password, user.getPassword())) {
      throw new BusinessException("密码错误");
    }
  }

  /**
   * 验证码登录
   */
  private void validateSmsCodeLogin(String phone, String smsCode, User user) {
    if (!StringUtils.hasText(smsCode)) {
      throw new BusinessException("验证码不能为空");
    }

    // 验证验证码（类型为2-登录）
    boolean verified = smsService.verifyCode(phone, smsCode, 2);
    if (!verified) {
      throw new BusinessException("验证码错误或已过期");
    }

    // 标记验证码为已使用
    smsService.markCodeUsed(phone, smsCode);
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void resetPassword(ResetPasswordRequest request) {
    if (request == null) {
      throw new BusinessException("请求参数不能为空");
    }

    String phone = request.getPhone();
    String code = request.getSmsCode();
    String newPassword = request.getNewPassword();

    if (!StringUtils.hasText(phone)) {
      throw new BusinessException("手机号不能为空");
    }
    if (!StringUtils.hasText(code)) {
      throw new BusinessException("验证码不能为空");
    }
    if (!StringUtils.hasText(newPassword)) {
      throw new BusinessException("新密码不能为空");
    }

    User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getPhone, phone));
    if (user == null) {
      throw new BusinessException("用户不存在");
    }

    // 验证验证码（类型为3-找回密码）
    boolean verified = smsService.verifyCode(phone, code, 3);
    if (!verified) {
      throw new BusinessException("验证码错误或已过期");
    }

    user.setPassword(passwordEncoder.encode(newPassword));
    userMapper.updateById(user);

    smsService.markCodeUsed(phone, code);

    // 清除该用户的登录Token
    String tokenKey = RedisConstants.LOGIN_TOKEN_KEY + user.getId();
    redisUtils.delete(tokenKey);

    log.info("密码重置成功 - userId: {}, phone: {}", user.getId(), phone);
  }

  @Override
  public void logout(String token) {
    if (token != null) {
      String realToken = jwtUtils.extractToken(token);
      Long userId = jwtUtils.getUserIdFromToken(realToken);
      if (userId != null) {
        String tokenKey = RedisConstants.LOGIN_TOKEN_KEY + userId;
        redisUtils.delete(tokenKey);
        log.info("用户退出登录: {}", userId);
      }
    }
  }

  @Override
  public String refreshToken(String token) {
    if (!StringUtils.hasText(token)) {
      throw new BusinessException("Token不能为空");
    }

    String realToken = jwtUtils.extractToken(token);
    if (realToken == null) {
      throw new BusinessException("无效的Token格式");
    }

    if (!jwtUtils.validateToken(realToken)) {
      throw new BusinessException("Token无效或已过期");
    }

    Long userId = jwtUtils.getUserIdFromToken(realToken);
    String phone = jwtUtils.getPhoneFromToken(realToken);

    if (userId == null || phone == null) {
      throw new BusinessException("Token信息不完整");
    }

    User user = userMapper.selectById(userId);
    if (user == null) {
      throw new BusinessException("用户不存在");
    }
    if (user.getStatus() != 1) {
      throw new BusinessException("账号已被禁用");
    }
    if (!phone.equals(user.getPhone())) {
      throw new BusinessException("Token信息与用户不匹配");
    }

    // 生成新Token
    String newToken = jwtUtils.generateToken(user.getId(), user.getPhone());

    // 从参数表获取Token有效期（秒）
    Long tokenExpireSeconds = sysParamService.getLongParam("jwt.expiration", 2592000L);

    // 更新Redis
    String tokenKey = RedisConstants.LOGIN_TOKEN_KEY + user.getId();
    redisUtils.set(tokenKey, newToken, tokenExpireSeconds);

    log.info("Token刷新成功 - userId: {}, phone: {}, 有效期: {} 秒", userId, phone, tokenExpireSeconds);

    return newToken;
  }
}
