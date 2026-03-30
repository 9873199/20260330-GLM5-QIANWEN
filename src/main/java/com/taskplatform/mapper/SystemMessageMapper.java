package com.taskplatform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.taskplatform.entity.SystemMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface SystemMessageMapper extends BaseMapper<SystemMessage> {

  @Select("SELECT * FROM system_message WHERE user_id = #{userId} AND is_read = 0 ORDER BY create_time DESC")
  List<SystemMessage> selectUnreadMessages(@Param("userId") Long userId);

  @Update("UPDATE system_message SET is_read = 1, read_time = NOW() WHERE user_id = #{userId} AND is_read = 0")
  int markAllAsRead(@Param("userId") Long userId);
}
