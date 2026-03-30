package com.taskplatform.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("task_chat")
public class TaskChat {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long taskId;
    
    private Long userId;
    
    private Integer messageType;
    
    private String content;  // 消息内容字段
    
    private Long replyToId;
    
    private Long replyToUserId;
    
    private String replyToContent;
    
    private Integer isDeleted;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}