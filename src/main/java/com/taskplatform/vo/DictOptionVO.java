package com.taskplatform.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DictOptionVO {
  private String label;
  private String value;
  private String cssClass;
  private Boolean isDefault;
}
