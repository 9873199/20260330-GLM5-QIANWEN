package com.taskplatform.vo;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class SysParamVO {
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
  private LocalDateTime createTime;
  private LocalDateTime updateTime;
}
