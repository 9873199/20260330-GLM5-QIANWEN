package com.taskplatform.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 提现订单实体类
 */
@Data
@TableName("withdraw_order")
public class WithdrawOrder {
    
    /** 订单ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 订单号 */
    private String orderNo;
    
    /** 用户ID */
    private Long userId;
    
    /** 提现金额 */
    private BigDecimal amount;
    
    /** 消耗积分 */
    private BigDecimal points;
    
    /** 提现方式：1-微信，2-支付宝 */
    private Integer withdrawType;
    
    /** 提现账号 */
    private String account;
    
    /** 账户姓名 */
    private String accountName;
    
    /** 状态：0-处理中，1-成功，2-失败 */
    private Integer status;
    
    /** 外部订单号 */
    private String outTradeNo;
    
    /** 关联的积分交易ID */
    private Long transactionId;
    
    /** 备注 */
    private String remark;
    
    /** 真实姓名 */
    private String realName;
    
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