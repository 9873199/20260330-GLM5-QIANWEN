package com.taskplatform.config;

import com.taskplatform.filter.TokenRefreshFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class FilterConfig {

  private final TokenRefreshFilter tokenRefreshFilter;

  @Bean
  public FilterRegistrationBean<TokenRefreshFilter> tokenRefreshFilterRegistration() {
    FilterRegistrationBean<TokenRefreshFilter> registration = new FilterRegistrationBean<>();
    registration.setFilter(tokenRefreshFilter);
    registration.addUrlPatterns("/*"); // 拦截所有请求
    registration.setOrder(1); // 设置优先级，越小的越先执行
    registration.setName("tokenRefreshFilter");
    return registration;
  }
}
