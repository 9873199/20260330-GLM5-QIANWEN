package com.taskplatform.util;

import java.time.LocalDateTime;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.taskplatform.entity.Task;
import com.taskplatform.entity.TaskParticipant;
import com.taskplatform.exception.BusinessException;
import com.taskplatform.mapper.TaskParticipantMapper;

/**
 * Utility class for task participation validation
 */
public class TaskParticipationValidationUtil {
    
    /**
     * 校验申请条件
     */
    public static void validateApplyTask(Task task, Long userId, TaskParticipantMapper taskParticipantMapper) {
        // 检查任务状态
        if (task.getStatus() != 0) {
            throw new BusinessException("任务不可申请");
        }

        // 检查任务是否锁定
        if (task.isLocked()) {
            throw new BusinessException("任务已锁定，无法申请");
        }

        // 检查任务时间范围
        LocalDateTime now = LocalDateTime.now();
        if (task.getStartTime() != null && now.isAfter(task.getStartTime())) {
            throw new BusinessException("任务已过开始时间，无法加入");
        }

        // 不能申请自己的任务
        if (task.getPublisherId().equals(userId)) {
            throw new BusinessException("不能申请自己的任务");
        }

        // 检查是否已申请
        LambdaQueryWrapper<TaskParticipant> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TaskParticipant::getTaskId, task.getId())
                   .eq(TaskParticipant::getUserId, userId);
        Long count = taskParticipantMapper.selectCount(queryWrapper);
        if (count > 0) {
            throw new BusinessException("已申请过该任务");
        }

        // 检查是否已达到最大人数
        Integer maxParticipants = task.getMaxParticipants() != null ? task.getMaxParticipants() : 4;
        Integer currentParticipants = task.getCurrentParticipants() != null ? task.getCurrentParticipants() : 0;

        if (currentParticipants >= maxParticipants) {
            throw new BusinessException("任务参与人数已满");
        }
    }
    
    /**
     * 校验是否可以退出任务
     */
    public static void validateQuitTask(Task task, Long userId, TaskParticipantMapper taskParticipantMapper) {
        // 检查任务是否存在
        if (task == null) {
            throw new BusinessException("任务不存在");
        }

        // 检查任务是否锁定（满员后锁定）
        if (task.isLocked()) {
            throw new BusinessException("任务已满员锁定，无法退出");
        }

        // 检查时间状态
        LocalDateTime now = LocalDateTime.now();
        if (task.getStartTime() != null) {
            if (now.isAfter(task.getStartTime())) {
                throw new BusinessException("任务已开始，无法退出");
            }
        }

        // 发布者不能退出（发布者要取消任务请使用取消接口）
        if (task.getPublisherId().equals(userId)) {
            throw new BusinessException("发布者不能退出任务，如需取消请使用取消接口");
        }

        // 检查任务状态（只有召集中可以进行中可退出）
        if (task.getStatus() != 0 && task.getStatus() != 1) {
            throw new BusinessException("当前任务状态不允许退出");
        }

        // 检查用户是否真的是参与者
        LambdaQueryWrapper<TaskParticipant> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(TaskParticipant::getTaskId, task.getId())
                   .eq(TaskParticipant::getUserId, userId);
        Long count = taskParticipantMapper.selectCount(queryWrapper);
        if (count == 0) {
            throw new BusinessException("您不是该任务的参与者");
        }
    }
}