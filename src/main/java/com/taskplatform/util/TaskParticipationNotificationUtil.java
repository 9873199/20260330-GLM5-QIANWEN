package com.taskplatform.util;

import com.taskplatform.entity.Task;
import com.taskplatform.entity.User;
import com.taskplatform.service.MessageService;
import com.taskplatform.mapper.UserMapper;

/**
 * Utility class for task participation notifications
 */
public class TaskParticipationNotificationUtil {
    
    /**
     * 发送退出通知
     */
    public static void sendQuitNotification(Task task, Long quitUserId, UserMapper userMapper, MessageService messageService) {
        User quitUser = userMapper.selectById(quitUserId);
        if (quitUser == null) {
            return;
        }

        String content = String.format("用户【%s】已退出任务【%s】，当前剩余%d人", 
                quitUser.getNickname(), 
                task.getTitle(),
                task.getCurrentParticipants());

        // 发送给发布者
        messageService.sendSystemMessage(
            task.getPublisherId(), 
            "任务退出通知", 
            content, 
            "task", 
            task.getId()
        );
    }
}