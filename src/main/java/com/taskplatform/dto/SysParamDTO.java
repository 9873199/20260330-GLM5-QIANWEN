package com.taskplatform.dto;

import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SysParamDTO {

  private Long id;

  @NotBlank(message = "参数键不能为空")
  private String paramKey;

  @NotBlank(message = "参数名称不能为空")
  private String paramName;

  @NotBlank(message = "参数值不能为空")
  private String paramValue;

  private Integer paramType = 1;

  private String dataType = "string";

  private String description;

  private Integer isEncrypted = 0;

  private Integer isEditable = 1;

  private Integer sort = 0;

  private Integer status = 1;
}
