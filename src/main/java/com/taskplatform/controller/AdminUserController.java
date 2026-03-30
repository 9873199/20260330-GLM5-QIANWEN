package com.taskplatform.controller;

import com.taskplatform.entity.User;
import com.taskplatform.mapper.UserMapper;
import com.taskplatform.common.api.ApiResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

/**
 * 临时管理用户创建控制器
 * 用于创建初始管理员账户
 */
@Slf4j
@RestController
@RequestMapping("/temp-admin")
@Api(tags = "临时管理用户接口")
@RequiredArgsConstructor
public class AdminUserController {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/create-admin")
    @ApiOperation("创建管理员用户")
    public ApiResult<String> createAdminUser() {
        // 检查是否已存在相同手机号的用户
        User existingUser = userMapper.selectByPhone("18888888888");
        if (existingUser != null) {
            return ApiResult.error("管理员用户已存在");
        }

        User adminUser = new User();
        adminUser.setPhone("18888888888"); // 使用虚拟手机号作为管理员账号
        adminUser.setPassword(passwordEncoder.encode("88888888")); // 设置指定密码
        adminUser.setNickname("admin");
        adminUser.setCreateTime(LocalDateTime.now());
        adminUser.setUpdateTime(LocalDateTime.now());

        userMapper.insert(adminUser);

        log.info("管理员用户创建成功 - userId: {}", adminUser.getId());
        return ApiResult.success("管理员用户创建成功");
    }
}