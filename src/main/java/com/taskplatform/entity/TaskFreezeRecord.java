package com.taskplatform.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 任务冻结记录实体类
 */
@Data
@TableName("task_freeze_record")
public class TaskFreezeRecord {
    
    /** 记录ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 任务ID */
    private Long taskId;
    
    /** 用户ID */
    private Long userId;
    
    /** 冻结积分 */
    private BigDecimal points;
    
    /** 关联的交易ID */
    private Long transactionId;
    
    /** 状态：0-冻结中，1-已解冻 */
    private Integer status;
    
    /** 解冻时间 */
    private LocalDateTime unfreezeTime;
    
    /** 解冻交易ID */
    private Long unfreezeTransactionId;
    
    /** 解冻提醒是否已发送：0-未发送，1-已发送 */
    private Integer remindSent;
    
    /** 提醒发送时间 */
    private LocalDateTime remindTime;
    
    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    /** 冻结时间 */
    private LocalDateTime freezeTime;
    
    /** 版本号（用于乐观锁） */
    @Version
    private Integer version;
    
    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}