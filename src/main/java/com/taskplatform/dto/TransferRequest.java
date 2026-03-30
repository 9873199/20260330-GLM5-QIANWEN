package com.taskplatform.dto;

import lombok.Data;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 积分互转请求DTO
 */
@Data
public class TransferRequest {
    
    /** 目标用户ID */
    @NotNull(message = "目标用户ID不能为空")
    private Long targetUserId;
    
    /** 转账金额 */
    @NotNull(message = "转账金额不能为空")
    private BigDecimal amount;
    
    /** 备注 */
    private String remark;
}