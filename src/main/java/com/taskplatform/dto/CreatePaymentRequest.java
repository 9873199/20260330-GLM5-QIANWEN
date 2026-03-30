package com.taskplatform.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class CreatePaymentRequest {

  @NotNull(message = "支付金额不能为空")
  private BigDecimal amount;

  @NotBlank(message = "业务订单号不能为空")
  private String bizOrderNo;

  @NotNull(message = "支付类型不能为空")
  private Integer paymentType; // 1-微信, 2-支付宝, 3-余额

  @NotNull(message = "业务类型不能为空")
  private Integer bizType; // 1-任务支付, 2-充值, 3-提现, 4-保证金

  private String description; // 支付描述

  private String openId; // 微信支付 JSAPI 时需要

  private Integer tradeType = 1; // 1-JSAPI, 2-NATIVE, 3-APP
}
