package com.taskplatform.vo;

import lombok.Data;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Data
public class ChatMessageVO
{
    private Long id;
    private Long taskId;
    private Long userId;
    private String userNickname;
    private String userAvatar;
    private String userAvatarThumb;
    private Integer messageType;
    private String content;

    // 回复相关信息
    private Long replyToId;
    private Long replyToUserId;
    private String replyToUserNickname;
    private String replyToContent;

    private LocalDateTime createTime;
    @SuppressWarnings("unused")
    private String createTimeStr; // 格式化后的时间，方便前端显示

    public String getCreateTimeStr()
    {
        if (createTime != null)
        {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            return createTime.format(formatter);
        }
        return null;
    }
}