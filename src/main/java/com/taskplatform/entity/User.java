package com.taskplatform.entity;


import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("user")
public class User {
  @TableId(type = IdType.AUTO)
  private Long id;

  private String phone;

  private String password;

  private String nickname;

  private String avatar; // 头像URL
  private String avatarThumb; // 头像缩略图
  private String signature; // 个性签名

  private Integer gender;

  private LocalDate birthday;

  private String realName;

  private String idCard;

  private String email;

  private java.math.BigDecimal balance;

  private java.math.BigDecimal frozenAmount;

  private Integer points;

  private Integer level;

  /**
   * 用户类型：1-前台用户，2-后台管理用户
   */
  private Integer userType;

  private Integer status;

  private String lastLoginIp;

  private LocalDateTime lastLoginTime;

  @TableField(fill = FieldFill.INSERT)
  private LocalDateTime createTime;

  @TableField(fill = FieldFill.INSERT_UPDATE)
  private LocalDateTime updateTime;

  @TableLogic
  private Integer deleted;
}
