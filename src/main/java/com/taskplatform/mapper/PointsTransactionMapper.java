package com.taskplatform.mapper;

import java.math.BigDecimal;
import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.taskplatform.entity.PointsTransaction;

/**
 * 积分流水Mapper
 */
@Mapper
public interface PointsTransactionMapper extends BaseMapper<PointsTransaction> {
    
    /**
     * 查询用户今日转账总金额
     */
    @Select("SELECT COALESCE(SUM(amount), 0) FROM points_transaction " +
            "WHERE user_id = #{userId} AND biz_type = 5 AND status = 1 " +
            "AND DATE(create_time) = CURDATE()")
    BigDecimal getTodayTransferTotal(@Param("userId") Long userId);
    
    /**
     * 查询用户今日转账总次数
     */
    @Select("SELECT COUNT(*) FROM points_transaction " +
            "WHERE user_id = #{userId} AND biz_type = 5 AND status = 1 " +
            "AND DATE(create_time) = CURDATE()")
    int getTodayTransferCount(@Param("userId") Long userId);
    
    /**
     * 查询用户今日提现总金额
     */
    @Select("SELECT COALESCE(SUM(ABS(amount)), 0) FROM points_transaction " +
            "WHERE user_id = #{userId} AND biz_type = 2 AND status = 1 " +
            "AND DATE(create_time) = CURDATE()")
    BigDecimal getTodayWithdrawTotal(@Param("userId") Long userId);
    
    /**
     * 根据流水号查询
     */
    @Select("SELECT * FROM points_transaction WHERE transaction_no = #{transactionNo}")
    PointsTransaction selectByTransactionNo(@Param("transactionNo") String transactionNo);
    
    /**
     * 根据业务ID查询
     */
    @Select("SELECT * FROM points_transaction WHERE biz_id = #{bizId} AND biz_type = #{bizType}")
    List<PointsTransaction> selectByBizId(@Param("bizId") String bizId, @Param("bizType") Integer bizType);
    
    /**
     * 根据用户ID查询交易记录（分页）
     */
    @Select("SELECT * FROM points_transaction WHERE user_id = #{userId} ORDER BY create_time DESC LIMIT #{offset}, #{limit}")
    List<PointsTransaction> selectByUserId(@Param("userId") Long userId, @Param("offset") Integer offset, @Param("limit") Integer limit);
    
    /**
     * 根据业务ID和类型查询
     */
    @Select("SELECT * FROM points_transaction WHERE biz_id = #{bizId} AND biz_type = #{bizType}")
    List<PointsTransaction> selectByBizIdAndType(@Param("bizId") String bizId, @Param("bizType") int bizType);
}