package com.taskplatform.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class SendChatRequest {
    
    @NotNull(message = "任务ID不能为空")
    private Long taskId;
    
    private Integer messageType = 1;  // 默认文本
    
    @NotBlank(message = "消息内容不能为空")
    private String content;
    
    private Long replyToId;  // 回复的消息ID（可选）
}