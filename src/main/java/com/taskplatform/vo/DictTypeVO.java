package com.taskplatform.vo;

import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

@Data
public class DictTypeVO {
  private Long id;
  private String dictType;
  private String dictName;
  private String description;
  private Integer isSystem;
  private Integer status;
  private Integer sort;
  private String createBy;
  private LocalDateTime createTime;
  private String updateBy;
  private LocalDateTime updateTime;
  private List<DictDataVO> dictDataList; // 关联的字典数据
}
