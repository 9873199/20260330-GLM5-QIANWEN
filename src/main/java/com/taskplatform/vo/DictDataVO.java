package com.taskplatform.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class DictDataVO {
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
  private LocalDateTime createTime;
  private String updateBy;
  private LocalDateTime updateTime;
}
