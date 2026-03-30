package com.taskplatform.service.task.handler;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.taskplatform.entity.Task;
import com.taskplatform.entity.User;
import com.taskplatform.mapper.TaskMapper;
import com.taskplatform.mapper.TaskParticipantMapper;
import com.taskplatform.mapper.UserMapper;
import com.taskplatform.service.MessageService;
import com.taskplatform.service.impl.AliyunSmsSender;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 组局成功处理器
 * 职责：处理组局成功后的通知逻辑和任务锁定
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class GroupSuccessHandler {
    
    private final TaskMapper taskMapper;
    private final TaskParticipantMapper taskParticipantMapper;
    private final UserMapper userMapper;
    private final MessageService messageService;
    private final AliyunSmsSender smsSender;
    
    /**
     * 处理组局成功
     * 
     * @param task 任务对象
     */
    @Transactional(rollbackFor = Exception.class)
    public void handle(Task task) {
        log.info("任务 {} 组局成功！", task.getId());
        
        // 1. 更新任务状态为已满员，并锁定
        task.setStatus(4); // 已满员
        task.setGroupSuccessTime(LocalDateTime.now());
        task.setIsLocked(1); // 锁定任务
        task.setLockTime(LocalDateTime.now());
        taskMapper.updateById(task);
        
        // 2. 获取所有参与用户ID（包括发布者）
        List<Long> participantUserIds = taskParticipantMapper.getParticipantUserIds(task.getId());
        participantUserIds.add(task.getPublisherId()); // 加入发布者
        
        // 3. 发送系统内消息
        String messageTitle = "组局成功通知";
        String messageContent = String.format("您参与的任务【%s】已组局成功，共%d人参与。任务已锁定，无法退出或取消。", 
            task.getTitle(), participantUserIds.size());
        
        messageService.batchSendSystemMessage(participantUserIds, messageTitle, messageContent, "task", task.getId());
        
        // 4. 发送短信通知
        for (Long userId : participantUserIds) {
            User user = userMapper.selectById(userId);
            if (user != null && user.getPhone() != null) {
                String smsContent = String.format("您参与的任务【%s】已组局成功，共%d人参与。任务已锁定，无法退出。", 
                    task.getTitle(), participantUserIds.size());
                smsSender.send(user.getPhone(), smsContent);
            }
        }
        
        log.info("组局成功通知已发送 - 任务ID: {}, 参与人数: {}, 任务已锁定", 
            task.getId(), participantUserIds.size());
    }
}