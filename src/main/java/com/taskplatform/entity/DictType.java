package com.taskplatform.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("sys_dict_type")
public class DictType {
  @TableId(type = IdType.AUTO)
  private Long id;

  private String dictType;

  private String dictName;

  private String description;

  private Integer isSystem;

  private Integer status;

  private Integer sort;

  private String createBy;

  @TableField(fill = FieldFill.INSERT)
  private LocalDateTime createTime;

  private String updateBy;

  @TableField(fill = FieldFill.INSERT_UPDATE)
  private LocalDateTime updateTime;

  @TableLogic
  private Integer deleted;
}
