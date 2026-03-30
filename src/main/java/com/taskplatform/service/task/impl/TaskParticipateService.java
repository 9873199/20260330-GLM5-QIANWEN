package com.taskplatform.service.task.impl;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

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
import com.taskplatform.service.task.handler.GroupSuccessHandler;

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

    /** 座位位置与索引的映射 */
    private static final Map<String, Integer> SEAT_INDEX_MAP = new HashMap<>();
    private static final Map<Integer, String> SEAT_POSITION_MAP = new HashMap<>();

    static
    {
        // 初始化座位映射
        SEAT_INDEX_MAP.put("north", 0);
        SEAT_INDEX_MAP.put("east", 1);
        SEAT_INDEX_MAP.put("south", 2);
        SEAT_INDEX_MAP.put("west", 3);

        SEAT_POSITION_MAP.put(0, "north");
        SEAT_POSITION_MAP.put(1, "east");
        SEAT_POSITION_MAP.put(2, "south");
        SEAT_POSITION_MAP.put(3, "west");
    }

    /**
     * 加入任务（带座位选择）
     * 
     * @param userId 用户ID
     * @param request 加入任务请求
     */
    @Transactional(rollbackFor = Exception.class)
    public void applyTaskWithSeat(Long userId, JoinTaskRequest request)
    {
        Task task = getTaskOrThrow(request.getTaskId());

        // 校验申请条件
        validateApplyTask(task, userId);

        // 校验座位是否可用
        validateSeatAvailability(task, request.getSeatPosition());

        // 获取座位索引
        Integer seatIndex = SEAT_INDEX_MAP.get(request.getSeatPosition());
        if (seatIndex == null)
        {
            throw new BusinessException("无效的座位位置，可选值：north, south, west, east");
        }

        // 创建参与记录
        createParticipantWithSeat(request.getTaskId(), userId, request.getSeatPosition(), seatIndex);

        // 更新任务参与人数
        int newCount = updateTaskParticipants(task);

        log.info("用户 {} 加入任务 {}，座位: {}，当前人数: {}/{}", userId, request.getTaskId(), request.getSeatPosition(), newCount,
                task.getMaxParticipants());

        // 检查是否组局成功（最后一人加入后自动组局成功）
        if (newCount >= task.getMaxParticipants()) {
            // 重新查询任务获取最新状态
            Task freshTask = getTaskOrThrow(task.getId());
            groupSuccessHandler.handle(freshTask);
        }
    }

    /**
     * 加入任务（兼容旧版本，自动分配座位）
     */
    @Transactional(rollbackFor = Exception.class)
    private void applyTask(Long userId, Long taskId)
    {
        Task task = getTaskOrThrow(taskId);

        // 校验申请条件
        validateApplyTask(task, userId);

        // 自动分配一个可用座位
        String availableSeat = getAvailableSeat(taskId);
        if (availableSeat == null)
        {
            throw new BusinessException("无可用的座位");
        }

        Integer seatIndex = SEAT_INDEX_MAP.get(availableSeat);

        /*
         * pointsService.freezePoints( userId, taskId, null, // amount 为 null，表示从参数表获取默认值 4, // freezeType: 4-加入任务
         * "加入任务冻结积分" // 添加 remark 参数 );
         */

        // 创建参与记录
        createParticipantWithSeat(taskId, userId, availableSeat, seatIndex);

        // 更新任务参与人数
        int newCount = updateTaskParticipants(task);

        log.info("用户 {} 加入任务 {}，自动分配座位: {}，当前人数: {}/{}", userId, taskId, availableSeat, newCount,
                task.getMaxParticipants());

        // 检查是否组局成功
        if (newCount >= task.getMaxParticipants())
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
        Task task = getTaskOrThrow(taskId);

        // 校验是否可以退出
        validateQuitTask(task, userId);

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
        sendQuitNotification(task, userId);
    }

    /**
     * 校验座位是否可用
     */
    private void validateSeatAvailability(Task task, String seatPosition)
    {
        // 检查座位是否已被占用
        int count = taskParticipantMapper.countBySeatPosition(task.getId(), seatPosition);
        if (count > 0)
        {
            throw new BusinessException("座位 " + getSeatChineseName(seatPosition) + " 已被占用");
        }
    }

    /**
     * 获取一个可用的座位
     */
    private String getAvailableSeat(Long taskId)
    {
        // 获取已占用的座位
        java.util.List<String> occupiedSeats = taskParticipantMapper.getOccupiedSeats(taskId);

        // 所有可能的座位
        String[] allSeats =
        { "north", "east", "south", "west" };

        // 找出第一个未占用的座位
        for (String seat : allSeats)
        {
            if (!occupiedSeats.contains(seat))
            {
                return seat;
            }
        }

        return null; // 没有可用座位
    }

    /**
     * 创建参与者记录（带座位）
     */
    private void createParticipantWithSeat(Long taskId, Long userId, String seatPosition, Integer seatIndex)
    {
        TaskParticipant participant = new TaskParticipant();
        participant.setTaskId(taskId);
        participant.setUserId(userId);
        participant.setSeatPosition(seatPosition);
        participant.setSeatIndex(seatIndex);
        participant.setJoinTime(LocalDateTime.now());
        participant.setStatus(1);
        participant.setNotifyStatus(0);
        taskParticipantMapper.insert(participant);
    }

    /**
     * 获取座位中文名称
     */
    private String getSeatChineseName(String seatPosition)
    {
        switch (seatPosition)
        {
        case "north":
            return "北";
        case "south":
            return "南";
        case "west":
            return "西";
        case "east":
            return "东";
        default:
            return seatPosition;
        }
    }

    // ... 原有的 validateApplyTask, validateQuitTask, updateTaskParticipants, sendQuitNotification, getTaskOrThrow 方法保持不变
    // ...

    /**
     * 校验申请条件
     */
    private void validateApplyTask(Task task, Long userId)
    {
        // 检查任务状态
        if (task.getStatus() != 0)
        {
            throw new BusinessException("任务不可申请");
        }

        // 检查任务是否锁定
        if (task.isLocked())
        {
            throw new BusinessException("任务已锁定，无法申请");
        }

        // 检查任务时间范围
        LocalDateTime now = LocalDateTime.now();
        if (task.getStartTime() != null && now.isAfter(task.getStartTime()))
        {
            throw new BusinessException("任务已过开始时间，无法加入");
        }

        // 不能申请自己的任务
        if (task.getPublisherId().equals(userId))
        {
            throw new BusinessException("不能申请自己的任务");
        }

        // 检查是否已申请
        Long count = taskParticipantMapper.selectCount(new LambdaQueryWrapper<TaskParticipant>()
                .eq(TaskParticipant::getTaskId, task.getId()).eq(TaskParticipant::getUserId, userId));
        if (count > 0)
        {
            throw new BusinessException("已申请过该任务");
        }

        // 检查是否已达到最大人数
        Integer maxParticipants = task.getMaxParticipants() != null ? task.getMaxParticipants() : 4;
        Integer currentParticipants = task.getCurrentParticipants() != null ? task.getCurrentParticipants() : 0;

        if (currentParticipants >= maxParticipants)
        {
            throw new BusinessException("任务参与人数已满");
        }
    }

    /**
     * 校验是否可以退出任务
     */
    private void validateQuitTask(Task task, Long userId)
    {
        // 检查任务是否存在
        if (task == null)
        {
            throw new BusinessException("任务不存在");
        }

        // 检查任务是否锁定（满员后锁定）
        if (task.isLocked())
        {
            throw new BusinessException("任务已满员锁定，无法退出");
        }

        // 检查时间状态
        LocalDateTime now = LocalDateTime.now();
        if (task.getStartTime() != null)
        {
            if (now.isAfter(task.getStartTime()))
            {
                throw new BusinessException("任务已开始，无法退出");
            }
        }

        // 发布者不能退出（发布者要取消任务请使用取消接口）
        if (task.getPublisherId().equals(userId))
        {
            throw new BusinessException("发布者不能退出任务，如需取消请使用取消接口");
        }

        // 检查任务状态（只有召集中可以进行中可退出）
        if (task.getStatus() != 0 && task.getStatus() != 1)
        {
            throw new BusinessException("当前任务状态不允许退出");
        }

        // 检查用户是否真的是参与者
        Long count = taskParticipantMapper.selectCount(new LambdaQueryWrapper<TaskParticipant>()
                .eq(TaskParticipant::getTaskId, task.getId()).eq(TaskParticipant::getUserId, userId));
        if (count == 0)
        {
            throw new BusinessException("您不是该任务的参与者");
        }
    }

    /**
     * 更新任务参与人数
     */
    private int updateTaskParticipants(Task task)
    {
        int current = task.getCurrentParticipants() != null ? task.getCurrentParticipants() : 0;
        int newCount = current + 1;
        task.setCurrentParticipants(newCount);
        taskMapper.updateById(task);
        return newCount;
    }

    /**
     * 发送退出通知
     */
    private void sendQuitNotification(Task task, Long quitUserId)
    {
        User quitUser = userMapper.selectById(quitUserId);
        if (quitUser == null)
            return;

        String content = String.format("用户【%s】已退出任务【%s】，当前剩余%d人", quitUser.getNickname(), task.getTitle(),
                task.getCurrentParticipants());

        // 发送给发布者
        messageService.sendSystemMessage(task.getPublisherId(), "任务退出通知", content, "task", task.getId());
    }

    /**
     * 获取任务或抛出异常
     */
    private Task getTaskOrThrow(Long taskId)
    {
        Task task = taskMapper.selectById(taskId);
        if (task == null)
        {
            throw new BusinessException("任务不存在");
        }
        return task;
    }
}