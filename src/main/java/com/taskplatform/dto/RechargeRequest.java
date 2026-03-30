package com.taskplatform.dto;

import lombok.Data;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 充值请求DTO
 */
@Data
public class RechargeRequest {
    
    /** 充值金额 */
    @NotNull(message = "充值金额不能为空")
    private BigDecimal amount;
    
    /** 支付方式：1-微信，2-支付宝 */
    @NotNull(message = "支付方式不能为空")
    private Integer paymentType;
}