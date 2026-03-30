package com.taskplatform.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("system_message")
public class SystemMessage {
  @TableId(type = IdType.AUTO)
  private Long id;

  private Long userId;

  private Integer messageType;

  private String title;

  private String content;

  private String bizType;

  private Long bizId;

  private Integer isRead;

  private LocalDateTime readTime;

  private Integer status;

  @TableField(fill = FieldFill.INSERT)
  private LocalDateTime createTime;

  @TableField(fill = FieldFill.INSERT_UPDATE)
  private LocalDateTime updateTime;
}
