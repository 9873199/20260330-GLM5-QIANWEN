package com.taskplatform.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("sys_dict_data")
public class DictData {
  @TableId(type = IdType.AUTO)
  private Long id;

  private String dictType;

  private String dictLabel;

  private String dictValue;

  private Integer dictSort;

  private String cssClass;

  private String listClass;

  private Integer isDefault;

  private String description;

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
