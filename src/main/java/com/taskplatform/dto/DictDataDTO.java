package com.taskplatform.dto;

import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DictDataDTO {

  private Long id;

  @NotBlank(message = "字典类型编码不能为空")
  private String dictType;

  @NotBlank(message = "字典标签不能为空")
  private String dictLabel;

  @NotBlank(message = "字典键值不能为空")
  private String dictValue;

  private Integer dictSort = 0;

  private String cssClass = "default";

  private String listClass;

  private Integer isDefault = 0;

  private String description;

  private Integer status = 1;
}
