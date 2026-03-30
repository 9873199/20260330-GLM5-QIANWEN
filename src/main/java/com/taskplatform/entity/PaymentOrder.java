package com.taskplatform.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("payment_order")
public class PaymentOrder {
  @TableId(type = IdType.AUTO)
  private Long id;

  private String orderNo;

  private String bizOrderNo;

  private Long userId;

  private BigDecimal amount;

  private Integer paymentType;

  private Integer bizType;

  private Integer status;

  private String transactionId;

  private LocalDateTime payTime;

  private LocalDateTime notifyTime;

  private String notifyData;

  private LocalDateTime expireTime;

  @TableField(fill = FieldFill.INSERT)
  private LocalDateTime createTime;

  @TableField(fill = FieldFill.INSERT_UPDATE)
  private LocalDateTime updateTime;
}
