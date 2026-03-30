package com.taskplatform.service.task.impl;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.taskplatform.dto.JoinTaskRequest;
import com.taskplatform.entity.Task;
import com.taskplatform.entity.TaskParticipant;
import com.taskplatform.entity.User;
import com.taskplatform.exception.BusinessException;
import com.taskplatform.mapper.TaskMapper;
import com.taskplatform.mapper.TaskParticipantMapper;
import com.taskplatform.mapper.UserMapper;
import com.taskplatform.service.MessageService;
import com.taskplatform.service.PointsService;
import com.taskplatform.service.SysParamService;
import com.taskplatform.service.task.handler.GroupSuccessHandler;
import com.taskplatform.util.TaskParticipationUtil;
import com.taskplatform.util.TaskParticipationValidationUtil;
import com.taskplatform.util.TaskParticipationNotificationUtil;
import com.taskplatform.util.TaskParticipationHelperUtil;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 任务参与服务 职责：处理用户加入、退出任务相关的业务逻辑
 */
@Slf4j @Service @RequiredArgsConstructor
public class TaskParticipateService
{

    private final TaskMapper taskMapper;
    private final TaskParticipantMapper taskParticipantMapper;
    private final UserMapper userMapper;
    private final MessageService messageService;
    private final PointsService pointsService;
    private final GroupSuccessHandler groupSuccessHandler;
    private final SysParamService sysParamService;

    /**
     * 加入任务（带座位选择）
     * 
     * @param userId 用户ID
     * @param request 加入任务请求
     */
    @Transactional(rollbackFor = Exception.class)
    public void applyTaskWithSeat(Long userId, JoinTaskRequest request)
    {
        Task task = TaskParticipationHelperUtil.getTaskOrThrow(request.getTaskId(), taskMapper);

        // 校验申请条件
        TaskParticipationValidationUtil.validateApplyTask(task, userId, taskParticipantMapper);

        // 校验座位是否可用
        TaskParticipationHelperUtil.validateSeatAvailability(task, request.getSeatPosition(), taskParticipantMapper);

        // 获取座位索引
        Integer seatIndex = TaskParticipationUtil.SEAT_INDEX_MAP.get(request.getSeatPosition());
        if (seatIndex == null)
        {
            throw new BusinessException("无效的座位位置，可选值：north, south, west, east");
        }

        // 创建参与记录
        TaskParticipationHelperUtil.createParticipantWithSeat(request.getTaskId(), userId, request.getSeatPosition(), seatIndex, taskParticipantMapper);

        // 更新任务参与人数
        int newCount = TaskParticipationHelperUtil.updateTaskParticipants(task, taskMapper);

        log.info("用户 {} 加入任务 {}，座位: {}，当前人数: {}/{}", userId, request.getTaskId(), request.getSeatPosition(), newCount,
                task.getMaxParticipants());

        // 检查是否组局成功（根据系统参数配置决定是否自动完成）
        Boolean autoCompleteEnabled = sysParamService.getBooleanParam("task.auto_complete_enabled", true);
        if (autoCompleteEnabled && newCount >= task.getMaxParticipants())
        {
            groupSuccessHandler.handle(task);
        }
    }



    /**
     * 参与者退出任务
     */
    @Transactional(rollbackFor = Exception.class)
    public void quitTask(Long userId, Long taskId)
    {
        Task task = TaskParticipationHelperUtil.getTaskOrThrow(taskId, taskMapper);

        // 校验是否可以退出
        TaskParticipationValidationUtil.validateQuitTask(task, userId, taskParticipantMapper);

        // 删除参与者记录
        LambdaUpdateWrapper<TaskParticipant> deleteWrapper = new LambdaUpdateWrapper<>();
        deleteWrapper.eq(TaskParticipant::getTaskId, taskId).eq(TaskParticipant::getUserId, userId);
        taskParticipantMapper.delete(deleteWrapper);

        // 更新任务当前参与人数
        int newCurrentParticipants = task.getCurrentParticipants() - 1;
        task.setCurrentParticipants(newCurrentParticipants);
        taskMapper.updateById(task);

        pointsService.unfreezePoints(
                userId, 
                taskId,
                null,   // amount 为 null，表示解冻全部
                "退出任务解冻积分"  // remark 参数
            );   
        
        log.info("用户 {} 退出任务 {}，释放座位，当前人数: {}/{}", userId, taskId, newCurrentParticipants, task.getMaxParticipants());

        // 发送退出通知给发布者
        TaskParticipationNotificationUtil.sendQuitNotification(task, userId, userMapper, messageService);
    }

}