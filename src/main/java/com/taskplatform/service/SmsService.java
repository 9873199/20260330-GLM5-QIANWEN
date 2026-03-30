package com.taskplatform.service;

public interface SmsService {
    
    /**
     * 发送验证码
     * @param phone 手机号
     * @param type 验证码类型：1-注册，2-登录，3-找回密码
     */
    void sendVerificationCode(String phone, Integer type);
    
    /**
     * 验证验证码
     * @param phone 手机号
     * @param code 验证码
     * @param type 验证码类型：1-注册，2-登录，3-找回密码
     * @return 是否验证通过
     */
    boolean verifyCode(String phone, String code, Integer type);
    
    /**
     * 标记验证码为已使用
     * @param phone 手机号
     * @param code 验证码
     */
    void markCodeUsed(String phone, String code);
}