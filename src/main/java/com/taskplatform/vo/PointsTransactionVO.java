package com.taskplatform.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 积分流水VO
 */
@Data
public class PointsTransactionVO {
    
    /** 交易流水号 */
    private String transactionNo;
    
    /** 业务类型：1-充值，2-提现，3-冻结，4-解冻，5-互转，6-任务奖励 */
    private Integer bizType;
    
    /** 业务类型描述 */
    private String bizTypeDesc;
    
    /** 业务ID */
    private String bizId;
    
    /** 变动金额 */
    private BigDecimal amount;
    
    /** 变动前余额 */
    private BigDecimal beforeBalance;
    
    /** 变动后余额 */
    private BigDecimal afterBalance;
    
    /** 对方用户ID */
    private Long targetUserId;
    
    /** 对方用户昵称 */
    private String targetUserNickname;
    
    /** 备注 */
    private String remark;
    
    /** 状态：0-处理中，1-成功，2-失败 */
    private Integer status;
    
    /** 创建时间 */
    private LocalDateTime createTime;
}