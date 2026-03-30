package com.taskplatform.util;

import java.time.LocalDateTime;
import java.util.List;
import com.taskplatform.entity.Task;
import com.taskplatform.entity.TaskParticipant;
import com.taskplatform.exception.BusinessException;
import com.taskplatform.mapper.TaskMapper;
import com.taskplatform.mapper.TaskParticipantMapper;

/**
 * Helper utility class for task participation operations
 */
public class TaskParticipationHelperUtil {
    
    /**
     * 校验座位是否可用
     */
    public static void validateSeatAvailability(Task task, String seatPosition, TaskParticipantMapper taskParticipantMapper) {
        // 检查座位是否已被占用
        int count = taskParticipantMapper.countBySeatPosition(task.getId(), seatPosition);
        if (count > 0) {
            throw new BusinessException("座位 " + getSeatChineseName(seatPosition) + " 已被占用");
        }
    }

    /**
     * 获取一个可用的座位
     */
    public static String getAvailableSeat(Long taskId, TaskParticipantMapper taskParticipantMapper) {
        // 获取已占用的座位
        List<String> occupiedSeats = taskParticipantMapper.getOccupiedSeats(taskId);

        // 所有可能的座位
        String[] allSeats = {"north", "east", "south", "west"};

        // 找出第一个未占用的座位
        for (String seat : allSeats) {
            if (!occupiedSeats.contains(seat)) {
                return seat;
            }
        }

        return null; // 没有可用座位
    }

    /**
     * 创建参与者记录（带座位）
     */
    public static void createParticipantWithSeat(Long taskId, Long userId, String seatPosition, Integer seatIndex, 
                                               TaskParticipantMapper taskParticipantMapper) {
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
    public static String getSeatChineseName(String seatPosition) {
        switch (seatPosition) {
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

    /**
     * 更新任务参与人数
     */
    public static int updateTaskParticipants(Task task, TaskMapper taskMapper) {
        int current = task.getCurrentParticipants() != null ? task.getCurrentParticipants() : 0;
        int newCount = current + 1;
        task.setCurrentParticipants(newCount);
        taskMapper.updateById(task);
        return newCount;
    }

    /**
     * 获取任务或抛出异常
     */
    public static Task getTaskOrThrow(Long taskId, TaskMapper taskMapper) {
        Task task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }
        return task;
    }
}