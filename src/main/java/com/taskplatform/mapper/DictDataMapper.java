package com.taskplatform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.taskplatform.entity.DictData;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface DictDataMapper extends BaseMapper<DictData> {

  @Select("SELECT * FROM sys_dict_data WHERE dict_type = #{dictType} AND status = 1 AND deleted = 0 ORDER BY dict_sort")
  List<DictData> selectByDictType(@Param("dictType") String dictType);

  @Select("SELECT * FROM sys_dict_data WHERE status = 1 AND deleted = 0 ORDER BY dict_type, dict_sort")
  List<DictData> selectAllEnabled();

  @Select("SELECT dict_value FROM sys_dict_data WHERE dict_type = #{dictType} AND dict_label = #{dictLabel} AND status = 1 AND deleted = 0")
  String getValueByLabel(@Param("dictType") String dictType, @Param("dictLabel") String dictLabel);

  @Select("SELECT dict_label FROM sys_dict_data WHERE dict_type = #{dictType} AND dict_value = #{dictValue} AND status = 1 AND deleted = 0")
  String getLabelByValue(@Param("dictType") String dictType, @Param("dictValue") String dictValue);
}
