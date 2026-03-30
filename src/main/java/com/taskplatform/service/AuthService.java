package com.taskplatform.service;

import com.taskplatform.dto.LoginRequest;
import com.taskplatform.dto.RegisterRequest;
import com.taskplatform.dto.ResetPasswordRequest;
import com.taskplatform.dto.SendSmsRequest;
import com.taskplatform.vo.LoginVO;

public interface AuthService {
    
    /**
     * 发送短信验证码
     */
    void sendSms(SendSmsRequest request);
    
    /**
     * 用户注册并自动登录
     */
    LoginVO register(RegisterRequest request);
    
    /**
     * 用户登录（支持密码登录和验证码登录）
     */
    LoginVO login(LoginRequest request);
    
    /**
     * 找回密码
     */
    void resetPassword(ResetPasswordRequest request);
    
    /**
     * 退出登录
     */
    void logout(String token);
    
    /**
     * 刷新Token
     */
    String refreshToken(String token);
}