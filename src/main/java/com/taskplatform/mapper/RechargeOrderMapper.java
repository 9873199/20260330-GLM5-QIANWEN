package com.taskplatform.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.taskplatform.entity.RechargeOrder;

/**
 * 充值订单Mapper
 */
@Mapper
public interface RechargeOrderMapper extends BaseMapper<RechargeOrder> {
    
    /**
     * 根据订单号查询（带行锁）
     */
    @Select("SELECT * FROM recharge_order WHERE order_no = #{orderNo} FOR UPDATE")
    RechargeOrder selectByOrderNoForUpdate(@Param("orderNo") String orderNo);
    
    /**
     * 根据外部订单号查询
     */
    @Select("SELECT * FROM recharge_order WHERE out_trade_no = #{outTradeNo}")
    RechargeOrder selectByOutTradeNo(@Param("outTradeNo") String outTradeNo);
    
    /**
     * 更新支付状态
     */
    @Update("UPDATE recharge_order SET payment_status = #{status}, out_trade_no = #{outTradeNo}, " +
            "notify_data = #{notifyData}, notify_time = NOW(), version = version + 1 " +
            "WHERE order_no = #{orderNo} AND payment_status = 0 AND version = #{version}")
    int updatePaymentStatus(@Param("orderNo") String orderNo,
                            @Param("status") Integer status,
                            @Param("outTradeNo") String outTradeNo,
                            @Param("notifyData") String notifyData,
                            @Param("version") Integer version);
    
    /**
     * 查询超时未支付的订单
     */
    @Select("SELECT * FROM recharge_order WHERE payment_status = 0 AND expire_time < NOW()")
    List<RechargeOrder> selectExpiredOrders();
}