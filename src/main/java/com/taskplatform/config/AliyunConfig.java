package com.taskplatform.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "aliyun")
public class AliyunConfig {

  // AccessKey配置
  private String accessKeyId;
  private String accessKeySecret;

  // 短信服务配置
  private SmsConfig sms = new SmsConfig();

  @Data
  public static class SmsConfig {
    private String signName; // 短信签名
    private String templateCode; // 短信模板Code
    private String endpoint; // 服务接入点
  }
}
