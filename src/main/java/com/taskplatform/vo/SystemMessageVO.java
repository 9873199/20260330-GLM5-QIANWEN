package com.taskplatform.vo;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import lombok.Data;

@Data
public class SystemMessageVO
{
    private Long id;
    private Long userId;
    private Integer messageType;
    private String title;
    private String content;
    private String bizType;
    private Long bizId;
    private Integer isRead;
    private LocalDateTime createTime;
    @SuppressWarnings("unused")
    private String createTimeStr;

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