package com.taskplatform.controller;

import com.taskplatform.common.api.ApiResult;
import com.taskplatform.dto.LoginRequest;
import com.taskplatform.dto.RegisterRequest;
import com.taskplatform.dto.ResetPasswordRequest;
import com.taskplatform.dto.SendSmsRequest;
import com.taskplatform.service.AuthService;
import com.taskplatform.vo.LoginVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@Slf4j
@Api(tags = "认证管理")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    
    private final AuthService authService;
    
    @PostMapping("/send-sms")
    @ApiOperation("发送验证码")
    public ApiResult<String> sendSms(@Valid @RequestBody SendSmsRequest request) {
        log.info("发送验证码请求: {}", request.getPhone());
        authService.sendSms(request);
        return ApiResult.success("验证码发送成功");
    }
    
    @PostMapping("/register")
    @ApiOperation("用户注册并自动登录")
    public ApiResult<LoginVO> register(@Valid @RequestBody RegisterRequest request) {
        log.info("用户注册请求: {}", request.getPhone());
        LoginVO loginVO = authService.register(request);
        return ApiResult.success("注册并登录成功", loginVO);
    }
    
    @PostMapping("/login")
    @ApiOperation("用户登录")
    public ApiResult<LoginVO> login(@Valid @RequestBody LoginRequest request) {
        log.info("用户登录请求: {}", request.getPhone());
        LoginVO loginVO = authService.login(request);
        return ApiResult.success("登录成功", loginVO);
    }
    
    @PostMapping("/reset-password")
    @ApiOperation("找回密码")
    public ApiResult<String> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        log.info("找回密码请求: {}", request.getPhone());
        authService.resetPassword(request);
        return ApiResult.success("密码重置成功");
    }
    
    @PostMapping("/logout")
    @ApiOperation("退出登录")
    public ApiResult<String> logout(@RequestHeader(value = "Authorization", required = false) String token) {
        authService.logout(token);
        return ApiResult.success("退出成功");
    }
    
    @PostMapping("/refresh-token")
    @ApiOperation("刷新Token")
    public ApiResult<String> refreshToken(@RequestHeader("Authorization") String token) {
        String newToken = authService.refreshToken(token);
        return ApiResult.success("刷新成功", newToken);
    }
}