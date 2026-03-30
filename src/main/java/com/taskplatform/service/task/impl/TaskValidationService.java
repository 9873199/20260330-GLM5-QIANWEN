package com.taskplatform.service.task.impl;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.taskplatform.common.constant.RedisConstants;
import com.taskplatform.dto.CreateTaskRequest;
import com.taskplatform.entity.Task;
import com.taskplatform.entity.TaskParticipant;
import com.taskplatform.exception.BusinessException;
import com.taskplatform.mapper.TaskParticipantMapper;
import com.taskplatform.service.task.handler.TimeConflictHandler;

import lombok.RequiredArgsConstructor;

/**
 * 任务校验服务
 * 职责：集中处理所有校验逻辑
 */
@Service
@RequiredArgsConstructor
public class TaskValidationService {
    
    private final TaskParticipantMapper taskParticipantMapper;
    private final TimeConflictHandler timeConflictHandler;
    
    /**
     * 校验创建任务参数
     */
    public void validateCreateTask(CreateTaskRequest request) {
        validateCoordinates(request.getLongitude(), request.getLatitude());
        validateRegion(request.getProvince(), request.getCity(), request.getDistrict());
//        validateContact(request.getTel());
        validateStartTime(request.getStartTime());
    }
    
    /**
     * 校验任务申请
     */
    public void validateApplyTask(Task task, Long userId) {
        // 检查任务状态
        if (task.getStatus() != 0) {
            throw new BusinessException("任务不可申请");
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
        Long count = taskParticipantMapper.selectCount(new LambdaQueryWrapper<TaskParticipant>()
                .eq(TaskParticipant::getTaskId, task.getId())
                .eq(TaskParticipant::getUserId, userId));
        if (count > 0) {
            throw new BusinessException("已申请过该任务");
        }
        
        // 检查是否已达到最大人数
        Integer maxParticipants = task.getMaxParticipants() != null ? 
            task.getMaxParticipants() : RedisConstants.TASK_DEFAULT_MAX_PARTICIPANTS;
        Integer currentParticipants = task.getCurrentParticipants() != null ? 
            task.getCurrentParticipants() : 0;
        
        if (currentParticipants >= maxParticipants) {
            throw new BusinessException("任务参与人数已满");
        }
    }
    
    /**
     * 校验时间冲突
     */
    public void validateTimeConflict(Long userId, LocalDateTime startTime, 
                                      Long excludeTaskId, String actionType) {
        timeConflictHandler.validate(userId, startTime, excludeTaskId, actionType);
    }
    
    private void validateCoordinates(Double longitude, Double latitude) {
        if (longitude == null || latitude == null) {
            throw new BusinessException("经纬度不能为空");
        }
        if (longitude < -180 || longitude > 180) {
            throw new BusinessException("经度必须在 -180 到 180 之间");
        }
        if (latitude < -90 || latitude > 90) {
            throw new BusinessException("纬度必须在 -90 到 90 之间");
        }
    }
    
    private void validateRegion(String province, String city, String district) {
        if (!StringUtils.hasText(province) || 
            !StringUtils.hasText(city) || 
            !StringUtils.hasText(district)) {
            throw new BusinessException("省、市、县不能为空");
        }
    }
    
    private void validateContact(String tel) {
        if (!StringUtils.hasText(tel)) {
            throw new BusinessException("联系电话不能为空");
        }
    }
    
    private LocalDateTime validateStartTime(String startTimeStr) {
        if (!StringUtils.hasText(startTimeStr)) {
            throw new BusinessException("开始时间不能为空");
        }
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        try {
            return LocalDateTime.parse(startTimeStr, formatter);
        } catch (DateTimeParseException e) {
            throw new BusinessException("时间格式不正确，请使用 yyyy-MM-dd HH:mm 格式");
        }
    }
}