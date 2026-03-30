package com.taskplatform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.taskplatform.entity.SmsCode;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface SmsCodeMapper extends BaseMapper<SmsCode> {

  /**
   * 根据手机号和验证码查询
   */
  @Select("SELECT * FROM sms_code WHERE phone = #{phone} AND code = #{code} " +
          "AND (#{type} IS NULL OR type = #{type}) " +
          "ORDER BY create_time DESC LIMIT 1")
  SmsCode selectByPhoneAndCode(@Param("phone") String phone, 
                                 @Param("code") String code, 
                                 @Param("type") Integer type);
}
