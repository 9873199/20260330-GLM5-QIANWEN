package com.taskplatform.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("sms_code")
public class SmsCode {
  @TableId(type = IdType.AUTO)
  private Long id;

  private String phone;

  private String code;

  private Integer type;

  private Integer status;

  private LocalDateTime expireTime;

  private LocalDateTime usedTime;

  private String bizId; // 阿里云短信回执ID

  @TableField(fill = FieldFill.INSERT)
  private LocalDateTime createTime;
}
