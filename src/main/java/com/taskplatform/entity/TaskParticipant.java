package com.taskplatform.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 任务参与者实体类
 */
@Data
@TableName("task_participant")
public class TaskParticipant {
    
    /** ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 任务ID */
    private Long taskId;
    
    /** 用户ID */
    private Long userId;
    
    /** 座位位置：north-北，south-南，west-西，east-东 */
    private String seatPosition;
    
    /** 座位索引：0-北，1-东，2-南，3-西 */
    private Integer seatIndex;
    
    /** 加入时间 */
    private LocalDateTime joinTime;
    
    /** 状态：0-已退出，1-参与中 */
    private Integer status;
    
    /** 通知状态：0-未通知，1-已通知 */
    private Integer notifyStatus;
    
    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}