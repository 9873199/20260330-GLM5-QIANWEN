//package com.taskplatform.config;
//
//import java.io.IOException;
//import java.nio.charset.StandardCharsets;
//import org.apache.commons.io.IOUtils;
//import org.springframework.boot.context.properties.ConfigurationProperties;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.core.io.Resource;
//import org.springframework.core.io.ResourceLoader;
//import com.wechat.pay.java.core.Config;
//import com.wechat.pay.java.core.RSAAutoCertificateConfig;
//import com.wechat.pay.java.service.payments.jsapi.JsapiService;
//import com.wechat.pay.java.service.payments.nativepay.NativePayService;
//import com.wechat.pay.java.service.refund.RefundService;
//import lombok.Data;
//
//@Data
//@Configuration
//@ConfigurationProperties(prefix = "wechat.pay")
//public class WechatPayConfig {
//
//  private String appId;
//  private String mchId;
//  private String apiKey;
//  private String apiV3Key;
//  private String mchSerialNo;
//  private Resource privateKeyPath;
//  private Resource privateCertPath;
//  private String notifyUrl;
//  private String refundNotifyUrl;
//
//  @javax.annotation.Resource
//  private ResourceLoader resourceLoader;
//
//  @Bean
//  public Config wechatPayConfiguration() throws IOException {
//      // 使用 Commons IO 读取文件
//      String privateKeyContent = IOUtils.toString(
//          privateKeyPath.getInputStream(), 
//          StandardCharsets.UTF_8.name()
//      );
//      
//      return new RSAAutoCertificateConfig.Builder()
//              .merchantId(mchId)
//              .privateKey(privateKeyContent)
//              .merchantSerialNumber(mchSerialNo)
//              .apiV3Key(apiV3Key)
//              .build();
//  }
//
//
//  @Bean
//  public NativePayService nativePayService(Config config) {
//    return new NativePayService.Builder().config(config).build();
//  }
//
//  @Bean
//  public JsapiService jsapiService(Config config) {
//    return new JsapiService.Builder().config(config).build();
//  }
//
//  @Bean
//  public RefundService refundService(Config config) {
//    return new RefundService.Builder().config(config).build();
//  }
//}
