package com.taskplatform.service;

import java.util.List;
import com.taskplatform.vo.SystemMessageVO;

public interface MessageService
{

    /**
     * 发送系统消息
     */
    void sendSystemMessage(Long userId, String title, String content, String bizType, Long bizId);

    /**
     * 批量发送系统消息
     */
    void batchSendSystemMessage(List<Long> userIds, String title, String content, String bizType, Long bizId);

    /**
     * 获取用户未读消息
     */
    List<SystemMessageVO> getUnreadMessages(Long userId);

    /**
     * 标记消息为已读
     */
    void markAsRead(Long messageId, Long userId);

    /**
     * 标记所有消息为已读
     */
    void markAllAsRead(Long userId);

    /**
     * 获取未读消息数量
     */
    int getUnreadCount(Long userId);
}
