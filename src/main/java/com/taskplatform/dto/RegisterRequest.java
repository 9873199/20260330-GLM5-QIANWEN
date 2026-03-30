package com.taskplatform.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

@Data @ApiModel("注册请求参数")
public class RegisterRequest
{

    @NotBlank(message = "手机号不能为空") @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确") @ApiModelProperty(value = "手机号", required = true, example = "13800138000")
    private String phone;

    @NotBlank(message = "验证码不能为空") @Pattern(regexp = "^\\d{4}$", message = "验证码格式不正确") @ApiModelProperty(value = "短信验证码", required = true, example = "1234")
    private String smsCode;

    @NotBlank(message = "密码不能为空") @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{8,20}$", message = "密码必须包含字母和数字，长度8-20位") @ApiModelProperty(value = "密码", required = true, example = "Password123")
    private String password;

    @ApiModelProperty(value = "昵称", example = "张三")
    private String nickname;

    @ApiModelProperty(value = "性别：0-未知，1-男，2-女", example = "1")
    private Integer gender;

    /** 头像URL */
    @ApiModelProperty(value = "头像URL", example = "http://example.com/avatar.jpg")
    private String avatar;
}