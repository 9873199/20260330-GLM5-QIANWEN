package com.taskplatform.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 积分流水实体类
 */
@Data
@TableName("points_transaction")
public class PointsTransaction {
    
    /** 交易ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 交易流水号 */
    private String transactionNo;
    
    /** 用户ID */
    private Long userId;
    
    /** 目标用户ID（转账时使用） */
    private Long targetUserId;
    
    /** 业务类型：1-充值，2-提现，3-冻结，4-解冻，5-互转，6-任务奖励 */
    private Integer bizType;
    
    /** 业务ID（任务ID/订单号等） */
    private String bizId;
    
    /** 变动金额（正数为增加，负数为减少） */
    private BigDecimal amount;
    
    /** 变动前可用余额 */
    private BigDecimal beforeBalance;
    
    /** 变动后可用余额 */
    private BigDecimal afterBalance;
    
    /** 变动前冻结余额 */
    private BigDecimal beforeFrozen;
    
    /** 变动后冻结余额 */
    private BigDecimal afterFrozen;
    
    /** 状态：0-处理中，1-成功，2-失败 */
    private Integer status;
    
    /** 备注 */
    private String remark;
    
    /** 外部订单号（支付/提现订单号） */
    private String outTradeNo;
    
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