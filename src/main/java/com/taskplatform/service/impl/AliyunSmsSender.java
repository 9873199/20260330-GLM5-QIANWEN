package com.taskplatform.service.impl;

import javax.annotation.PostConstruct;
import org.springframework.stereotype.Component;
import com.aliyun.dysmsapi20170525.Client;
import com.aliyun.dysmsapi20170525.models.SendSmsRequest;
import com.aliyun.dysmsapi20170525.models.SendSmsResponse;
import com.aliyun.tea.TeaException;
import com.aliyun.teautil.models.RuntimeOptions;
import com.taskplatform.config.AliyunSmsConfig;
import lombok.extern.slf4j.Slf4j;

/**
 * 阿里云短信发送器 - 最终简单版 使用标准SDK方式，不手动构建请求头
 */
@Slf4j
@Component
public class AliyunSmsSender {

  private Client client;
  private final AliyunSmsConfig smsConfig;

  public AliyunSmsSender(AliyunSmsConfig smsConfig) {
    this.smsConfig = smsConfig;
  }

  @PostConstruct
  public void init() {
    try {
      log.info("========== 阿里云短信客户端初始化（官方推荐方式） ==========");

      // 1. 创建凭证客户端（自动从环境变量、系统属性、配置文件等获取）
      com.aliyun.credentials.Client credentialClient = new com.aliyun.credentials.Client();

      // 2. 创建配置
      com.aliyun.teaopenapi.models.Config config = new com.aliyun.teaopenapi.models.Config()
          .setCredential(credentialClient).setEndpoint("dysmsapi.aliyuncs.com");

      // 3. 创建短信客户端
      this.client = new Client(config);

      log.info("✅ 阿里云短信客户端初始化成功（使用credentials-java自动管理凭证）");

    } catch (Exception e) {
      log.error("❌ 阿里云短信客户端初始化失败", e);
    }
  }

  /**
   * 发送短信
   */
  public boolean send(String phone, String code) {
    if (client == null) {
      log.error("短信客户端未初始化");
      return false;
    }

    try {
      // 1. 构建请求
      SendSmsRequest request = new SendSmsRequest().setPhoneNumbers(phone)
          .setSignName(smsConfig.getSignName()).setTemplateCode(smsConfig.getTemplateCode())
          .setTemplateParam(String.format("{\"code\":\"%s\"}", code));

      // 2. 设置运行时选项
      RuntimeOptions runtime = new RuntimeOptions();

      // 3. 发送请求
      SendSmsResponse response = client.sendSmsWithOptions(request, runtime);

      // 4. 判断结果
      String resultCode = response.getBody().getCode();
      boolean success = "OK".equals(resultCode);

      if (success) {
        log.info("✅ 短信发送成功 - 手机号: {}, BizId: {}", phone, response.getBody().getBizId());
      } else {
        log.warn("❌ 短信发送失败 - Code: {}, Message: {}", resultCode, response.getBody().getMessage());
      }

      return success;

    } catch (TeaException e) {
      log.error("短信发送异常 - 错误码: {}, 消息: {}, 诊断: {}", e.getCode(), e.getMessage(),
          e.getData().get("Recommend"));
      return false;
    } catch (Exception e) {
      log.error("短信发送异常", e);
      return false;
    }
  }
}
