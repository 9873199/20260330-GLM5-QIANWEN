package com.taskplatform.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.taskplatform.entity.WithdrawOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 提现订单Mapper
 */
@Mapper
public interface WithdrawOrderMapper extends BaseMapper<WithdrawOrder> {
    
    /**
     * 根据订单号查询（带行锁）
     */
    @Select("SELECT * FROM withdraw_order WHERE order_no = #{orderNo} FOR UPDATE")
    WithdrawOrder selectByOrderNoForUpdate(@Param("orderNo") String orderNo);
    
    /**
     * 查询用户今日提现总额
     */
    @Select("SELECT COALESCE(SUM(amount), 0) FROM withdraw_order " +
            "WHERE user_id = #{userId} AND status = 1 " +
            "AND DATE(create_time) = CURDATE()")
    BigDecimal getTodayWithdrawTotal(@Param("userId") Long userId);
    
    /**
     * 查询待处理的提现订单
     */
    @Select("SELECT * FROM withdraw_order WHERE status = 0 ORDER BY create_time ASC")
    List<WithdrawOrder> selectPendingOrders();
    
    /**
     * 更新提现状态
     */
    @Update("UPDATE withdraw_order SET status = #{status}, remark = #{remark}, " +
            "version = version + 1 WHERE id = #{id} AND version = #{version}")
    int updateStatus(@Param("id") Long id,
                     @Param("status") Integer status,
                     @Param("remark") String remark,
                     @Param("version") Integer version);
}