package com.taskplatform.dto;

import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DictTypeDTO {

  private Long id;

  @NotBlank(message = "字典类型编码不能为空")
  private String dictType;

  @NotBlank(message = "字典类型名称不能为空")
  private String dictName;

  private String description;

  private Integer isSystem = 0;

  private Integer status = 1;

  private Integer sort = 0;
}
