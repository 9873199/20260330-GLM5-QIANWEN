package com.taskplatform.vo;

import lombok.Data;
import java.util.List;

@Data
public class ChatListVO {
    private List<ChatMessageVO> messages;
    private Long total;
    private Long lastId;  // 最后一次查询的最后一条消息ID，用于下次查询
    private Boolean hasMore;
}