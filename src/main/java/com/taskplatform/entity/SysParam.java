package com.taskplatform.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("sys_param")
public class SysParam {
  @TableId(type = IdType.AUTO)
  private Long id;

  private String paramKey;

  private String paramName;

  private String paramValue;

  private Integer paramType;

  private String dataType;

  private String description;

  private Integer isEncrypted;

  private Integer isEditable;

  private Integer sort;

  private Integer status;

  private String createBy;

  @TableField(fill = FieldFill.INSERT)
  private LocalDateTime createTime;

  private String updateBy;

  @TableField(fill = FieldFill.INSERT_UPDATE)
  private LocalDateTime updateTime;

  @TableLogic
  private Integer deleted;
}
