package com.taskplatform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.taskplatform.entity.PointsAccount;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;

/**
 * 积分账户Mapper
 */
@Mapper
public interface PointsAccountMapper extends BaseMapper<PointsAccount> {
    
    /**
     * 根据用户ID查询账户（带行锁）
     */
    @Select("SELECT * FROM user_points_account WHERE user_id = #{userId} FOR UPDATE")
    PointsAccount selectByUserIdForUpdate(@Param("userId") Long userId);
    
    /**
     * 增加可用余额
     */
    @Update("UPDATE user_points_account SET balance = balance + #{amount}, version = version + 1 " +
            "WHERE user_id = #{userId} AND version = #{version}")
    int increaseBalance(@Param("userId") Long userId, 
                        @Param("amount") BigDecimal amount, 
                        @Param("version") Integer version);
    
    /**
     * 减少可用余额
     */
    @Update("UPDATE user_points_account SET balance = balance - #{amount}, version = version + 1 " +
            "WHERE user_id = #{userId} AND balance >= #{amount} AND version = #{version}")
    int decreaseBalance(@Param("userId") Long userId, 
                        @Param("amount") BigDecimal amount, 
                        @Param("version") Integer version);
    
    /**
     * 增加冻结余额
     */
    @Update("UPDATE user_points_account SET frozen_balance = frozen_balance + #{amount}, version = version + 1 " +
            "WHERE user_id = #{userId} AND version = #{version}")
    int increaseFrozen(@Param("userId") Long userId, 
                       @Param("amount") BigDecimal amount, 
                       @Param("version") Integer version);
    
    /**
     * 减少冻结余额
     */
    @Update("UPDATE user_points_account SET frozen_balance = frozen_balance - #{amount}, version = version + 1 " +
            "WHERE user_id = #{userId} AND frozen_balance >= #{amount} AND version = #{version}")
    int decreaseFrozen(@Param("userId") Long userId, 
                       @Param("amount") BigDecimal amount, 
                       @Param("version") Integer version);
}