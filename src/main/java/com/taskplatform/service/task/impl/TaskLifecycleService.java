package com.taskplatform.service.task.impl;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.taskplatform.entity.Task;
import com.taskplatform.entity.TaskApply;
import com.taskplatform.entity.TaskParticipant;
import com.taskplatform.exception.BusinessException;
import com.taskplatform.mapper.TaskApplyMapper;
import com.taskplatform.mapper.TaskMapper;
import com.taskplatform.mapper.TaskParticipantMapper;
import com.taskplatform.service.PointsService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 任务生命周期服务
 * 职责：处理任务状态变更、完成、取消等生命周期操作
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TaskLifecycleService {
    
    private final PointsService pointsService;
    private final TaskMapper taskMapper;
    private final TaskApplyMapper taskApplyMapper;
    private final TaskParticipantMapper taskParticipantMapper;
    
    /**
     * 接受申请
     * 
     * @param taskId 任务ID
     * @param applicantId 申请人ID
     * @param publisherId 发布者ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void acceptApplication(Long taskId, Long applicantId, Long publisherId) {
        Task task = getTaskOrThrow(taskId);
        
        if (!task.getPublisherId().equals(publisherId)) {
            throw new BusinessException("无权操作");
        }
        
        // 检查任务是否锁定
        if (task.isLocked()) {
            throw new BusinessException("任务已锁定，无法接受申请");
        }
        
        // 检查时间状态
        LocalDateTime now = LocalDateTime.now();
        if (task.getStartTime() != null && now.isAfter(task.getStartTime())) {
            throw new BusinessException("任务已开始，无法接受申请");
        }
        
        // 更新申请状态
        updateApplyStatus(taskId, applicantId, 1);
        
        // 更新任务状态和接受者
        task.setReceiverId(applicantId);
        task.setStatus(1); // 进行中
        taskMapper.updateById(task);
        
        // 拒绝其他申请
        rejectOtherApplications(taskId, applicantId);
    }
    
    /**
     * 完成任务
     * 
     * @param taskId 任务ID
     * @param userId 用户ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void completeTask(Long taskId, Long userId) {
        Task task = getTaskOrThrow(taskId);
        
        if (!canCompleteTask(task, userId)) {
            throw new BusinessException("无权操作");
        }
        
        if (task.getStatus() != 1) {
            throw new BusinessException("只有进行中的任务才能完成");
        }
        
        task.setStatus(2); // 已完成
        task.setCompleteTime(LocalDateTime.now());
        taskMapper.updateById(task);
        
        log.info("任务完成 - taskId: {}, userId: {}", taskId, userId);
    }
    
    /**
     * 取消任务
     * 
     * @param taskId 任务ID
     * @param userId 用户ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void cancelTask(Long taskId, Long userId) {
        Task task = getTaskOrThrow(taskId);
        
        if (!task.getPublisherId().equals(userId)) {
            throw new BusinessException("无权操作");
        }
        
        // 校验是否可以取消
        validateCancelTask(task);
        
        task.setStatus(3); // 已取消
        taskMapper.updateById(task);
        
        pointsService.unfreezePoints(
                userId, 
                taskId,
                null,   // amount 为 null，表示解冻全部
                "任务取消解冻积分"  // remark 参数
            );
        
        // 删除所有参与记录
        deleteParticipants(taskId);
        
        log.info("任务取消 - taskId: {}, userId: {}", taskId, userId);
    }
    
    /**
     * 校验是否可以取消任务
     */
    private void validateCancelTask(Task task) {
        // 检查任务是否锁定（满员后锁定）
        if (task.isLocked()) {
            throw new BusinessException("任务已满员锁定，无法取消");
        }
        
        // 检查时间状态
        LocalDateTime now = LocalDateTime.now();
        if (task.getStartTime() != null && now.isAfter(task.getStartTime())) {
            throw new BusinessException("任务已开始，无法取消");
        }
        
        // 只有待接单和召集中状态可以取消
        if (task.getStatus() != 0) {
            throw new BusinessException("只有待接单的任务可以取消");
        }
    }
    
    /**
     * 获取任务或抛出异常
     */
    private Task getTaskOrThrow(Long taskId) {
        Task task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }
        return task;
    }
    
    /**
     * 判断是否有权完成任务
     */
    private boolean canCompleteTask(Task task, Long userId) {
        return task.getPublisherId().equals(userId) || 
               (task.getReceiverId() != null && task.getReceiverId().equals(userId));
    }
    
    /**
     * 更新申请状态
     */
    private void updateApplyStatus(Long taskId, Long applicantId, Integer status) {
        LambdaUpdateWrapper<TaskApply> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(TaskApply::getTaskId, taskId)
               .eq(TaskApply::getUserId, applicantId)
               .set(TaskApply::getStatus, status);
        taskApplyMapper.update(null, wrapper);
    }
    
    /**
     * 拒绝其他申请
     */
    private void rejectOtherApplications(Long taskId, Long acceptedUserId) {
        LambdaUpdateWrapper<TaskApply> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(TaskApply::getTaskId, taskId)
               .ne(TaskApply::getUserId, acceptedUserId)
               .set(TaskApply::getStatus, 2);
        taskApplyMapper.update(null, wrapper);
    }
    
    /**
     * 删除参与者记录
     */
    private void deleteParticipants(Long taskId) {
        LambdaUpdateWrapper<TaskParticipant> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(TaskParticipant::getTaskId, taskId);
        taskParticipantMapper.delete(wrapper);
    }
}