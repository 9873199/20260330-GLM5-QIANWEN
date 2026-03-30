package com.taskplatform.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class PaymentVO {
  private Long id;
  private String orderNo;
  private String bizOrderNo;
  private Long userId;
  private BigDecimal amount;
  private Integer paymentType; // 1-微信, 2-支付宝, 3-余额
  private Integer bizType; // 1-任务支付, 2-充值, 3-提现, 4-保证金
  private Integer status; // 0-待支付, 1-支付成功, 2-支付失败, 3-已取消, 4-已退款
  private String transactionId;
  private LocalDateTime payTime;
  private LocalDateTime expireTime;
  private LocalDateTime createTime;
}
