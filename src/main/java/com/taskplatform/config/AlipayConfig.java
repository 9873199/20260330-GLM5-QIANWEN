package com.taskplatform.config;

import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "alipay")
public class AlipayConfig {

  private String appId;
  private String merchantPrivateKey;
  private String alipayPublicKey;
  private String serverUrl;
  private String notifyUrl;
  private String returnUrl;
  private String format = "json";
  private String charset = "utf-8";
  private String signType = "RSA2";

  @Bean
  public AlipayClient alipayClient() {
    return new DefaultAlipayClient(serverUrl, appId, merchantPrivateKey, format, charset,
        alipayPublicKey, signType);
  }
}
