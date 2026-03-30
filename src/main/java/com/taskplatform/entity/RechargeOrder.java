package com.taskplatform.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 充值订单实体类
 */
@Data
@TableName("recharge_order")
public class RechargeOrder {
    
    /** 订单ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 订单号 */
    private String orderNo;
    
    /** 用户ID */
    private Long userId;
    
    /** 充值金额 */
    private BigDecimal amount;
    
    /** 获得积分 */
    private BigDecimal points;
    
    /** 支付方式：1-微信，2-支付宝 */
    private Integer paymentType;
    
    /** 支付状态：0-待支付，1-支付成功，2-支付失败 */
    private Integer paymentStatus;
    
    /** 外部订单号 */
    private String outTradeNo;
    
    /** 关联的积分交易ID */
    private Long transactionId;
    
    /** 回调数据 */
    private String notifyData;
    
    /** 回调时间 */
    private LocalDateTime notifyTime;
    
    /** 过期时间 */
    private LocalDateTime expireTime;
    
    /** 乐观锁版本号 */
    @Version
    private Integer version;
    
    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}