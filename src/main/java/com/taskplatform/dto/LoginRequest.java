package com.taskplatform.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

@Data
@ApiModel("登录请求参数")
public class LoginRequest {

    @NotBlank(message = "用户名不能为空")
    @ApiModelProperty(value = "用户名（仅支持admin）", required = true, example = "admin")
    private String phone;
    
    // 密码和验证码二选一
    @ApiModelProperty(value = "密码（和验证码二选一）", example = "Password123")
    private String password;
    
    @ApiModelProperty(value = "验证码（和密码二选一）", example = "1234")
    private String smsCode;
    
    @ApiModelProperty(value = "登录类型：1-密码登录，2-验证码登录", example = "1")
    private Integer loginType;  // 1-密码登录，2-验证码登录

    @ApiModelProperty(value = "用户类型：1-前台用户，2-后台管理用户", example = "1")
    private Integer userType;  // 1-前台用户，2-后台管理用户
}