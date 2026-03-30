package com.taskplatform.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 提现请求DTO
 */
@Data
public class WithdrawRequest {
    
    /** 提现金额 */
    @NotNull(message = "提现金额不能为空")
    private BigDecimal amount;
    
    /** 提现方式：1-微信，2-支付宝 */
    @NotNull(message = "提现方式不能为空")
    private Integer withdrawType;
    
    /** 提现账号 */
    @NotBlank(message = "提现账号不能为空")
    private String account;
    
    /** 账户姓名 */
    @NotBlank(message = "账户姓名不能为空")
    private String accountName;
    
    /** 真实姓名 */
    private String realName;
    
    /** 备注 */
    private String remark;
}