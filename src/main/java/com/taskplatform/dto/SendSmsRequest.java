package com.taskplatform.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

@Data
@ApiModel("发送短信请求参数")
public class SendSmsRequest {

  @NotBlank(message = "手机号不能为空")
  @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
  @ApiModelProperty(value = "手机号", required = true, example = "13800138000")
  private String phone;

  @ApiModelProperty(value = "短信类型：1-注册，2-登录，3-找回密码", example = "1")
  private Integer type = 1; // 默认注册类型
}
