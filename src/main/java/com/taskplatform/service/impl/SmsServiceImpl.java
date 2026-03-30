package com.taskplatform.service.impl;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.taskplatform.common.constant.RedisConstants;
import com.taskplatform.entity.SmsCode;
import com.taskplatform.exception.BusinessException;
import com.taskplatform.mapper.SmsCodeMapper;
import com.taskplatform.service.SmsService;
import com.taskplatform.util.RedisUtils;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class SmsServiceImpl implements SmsService {

  private final SmsCodeMapper smsCodeMapper;
  private final RedisUtils redisUtils;
  private final AliyunSmsSender aliyunSmsSender; // 使用官方推荐版本

  @Override
  public void sendVerificationCode(String phone, Integer type) {
      // 1. 检查发送频率
      String rateLimitKey = RedisConstants.SMS_RATE_LIMIT_KEY + phone;
      Long expire = redisUtils.getExpire(rateLimitKey);
      if (expire != null && expire > 0) {
        throw new BusinessException("发送太频繁，请稍后再试");
      }

      // 2. 生成4位验证码
      String code = "0000";//RandomUtil.randomNumbers(4);

      // 3. 保存到数据库
      SmsCode smsCode = new SmsCode();
      smsCode.setPhone(phone);
      smsCode.setCode(code);
      smsCode.setType(type);
      smsCode.setExpireTime(LocalDateTime.now().plusMinutes(5));
      smsCode.setStatus(0);
      smsCodeMapper.insert(smsCode);

      // 4. 调用阿里云发送短信
      boolean sent = true;//aliyunSmsSender.send(phone, code);

      if (!sent) {
        throw new BusinessException("短信发送失败");
      }

      // 5. 保存到Redis
      String codeKey = RedisConstants.SMS_CODE_KEY + phone;
      redisUtils.set(codeKey, code, RedisConstants.SMS_CODE_EXPIRE);

      // 6. 设置频率限制（60秒）
      redisUtils.set(rateLimitKey, "1", 60);

      log.info("验证码发送成功 - 手机号: {}, 验证码: {}", phone, code);

  }

  @Override
  public boolean verifyCode(String phone, String code, Integer type) {
    String codeKey = RedisConstants.SMS_CODE_KEY + phone;
    String redisCode = redisUtils.get(codeKey);
    return code != null && code.equals(redisCode);
  }

  @Override
  public void markCodeUsed(String phone, String code) {
    String codeKey = RedisConstants.SMS_CODE_KEY + phone;
    redisUtils.delete(codeKey);
  }
}
