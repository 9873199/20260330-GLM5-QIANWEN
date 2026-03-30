package com.taskplatform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.taskplatform.entity.SysParam;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SysParamMapper extends BaseMapper<SysParam> {

  /**
   * 查询所有启用状态的参数
   */
  @Select("SELECT * FROM sys_param WHERE status = 1 AND deleted = 0")
  List<SysParam> selectAllEnabled();

  /**
   * 根据参数键查询
   */
  @Select("SELECT * FROM sys_param WHERE param_key = #{paramKey} AND status = 1 AND deleted = 0")
  SysParam selectByKey(String paramKey);
}
