package com.taskplatform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.taskplatform.entity.DictType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface DictTypeMapper extends BaseMapper<DictType> {

  @Select("SELECT * FROM sys_dict_type WHERE status = 1 AND deleted = 0 ORDER BY sort")
  List<DictType> selectAllEnabled();

  @Select("SELECT * FROM sys_dict_type WHERE dict_type = #{dictType} AND status = 1 AND deleted = 0")
  DictType selectByType(String dictType);
}
