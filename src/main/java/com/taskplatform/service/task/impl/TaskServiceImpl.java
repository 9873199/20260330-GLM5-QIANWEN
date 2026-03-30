package com.taskplatform.service.task.impl;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.taskplatform.dto.CreateTaskRequest;
import com.taskplatform.dto.JoinTaskRequest;
import com.taskplatform.service.task.TaskService;
import com.taskplatform.vo.TaskDetailVO;
import com.taskplatform.vo.TaskVO;

import lombok.RequiredArgsConstructor;

/**
 * 任务服务实现类（重构后）
 * 职责：协调各子服务，作为门面模式的门面
 */
@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {
    
    private final TaskCreateService taskCreateService;
    private final TaskQueryService taskQueryService;
    private final TaskParticipateService taskParticipateService;
    private final TaskLifecycleService taskLifecycleService;
    
    @Override
    public TaskVO createTask(Long userId, CreateTaskRequest request) {
        return taskCreateService.createTask(userId, request);
    }
    
    @Override
    public Page<TaskVO> getTaskList(Integer pageNum, Integer pageSize, 
                                     Double longitude, Double latitude,
                                     String province, String city, String district,
                                     Integer status) {
        return taskQueryService.getTaskList(pageNum, pageSize, longitude, latitude,
            province, city, district, status);
    }
    
    @Override
    public List<TaskVO> getNearbyTasks(Double longitude, Double latitude, 
                                        Double radius, Integer status) {
        return taskQueryService.getNearbyTasks(longitude, latitude, radius, status);
    }
    
    @Override
    public Page<TaskVO> getUserParticipatedTasks(Integer pageNum, Integer pageSize,
                                                  Long userId, String participateType) {
        return taskQueryService.getUserParticipatedTasks(pageNum, pageSize, userId, participateType);
    }
    
    @Override
    public TaskVO getTaskDetail(Long taskId) {
        return taskQueryService.getTaskDetail(taskId);
    }
    
    @Override
    public void updateTaskStatus(Long userId, Long taskId, Integer status) {
        // 状态更新逻辑可以放在TaskLifecycleService中
        // 这里简化处理，实际可能需要专门的状态更新服务
    }
    
    @Override
    public void acceptApplication(Long taskId, Long applicantId, Long publisherId) {
        taskLifecycleService.acceptApplication(taskId, applicantId, publisherId);
    }
    
    @Override
    public void completeTask(Long taskId, Long userId) {
        taskLifecycleService.completeTask(taskId, userId);
    }
    
    @Override
    public void cancelTask(Long taskId, Long userId) {
        taskLifecycleService.cancelTask(taskId, userId);
    }
    
    @Override
    public Double calculateDistanceToTask(Long taskId, Double userLng, Double userLat) {
        return taskQueryService.calculateDistanceToTask(taskId, userLng, userLat);
    }
    
    @Override
    public List<TaskVO> getUserTasksByTime(Long userId, LocalDateTime startTime) {
        return taskQueryService.getUserTasksByTime(userId, startTime);
    }
    
    @Override
    public TaskDetailVO getTaskDetailEnhanced(Long taskId) {
        return taskQueryService.getTaskDetailEnhanced(taskId);
    }
    
    @Override
    public void quitTask(Long userId, Long taskId) {
        taskParticipateService.quitTask(userId, taskId);
    }
    
    @Override
    public void applyTaskWithSeat(Long userId, JoinTaskRequest request) {
        taskParticipateService.applyTaskWithSeat(userId, request);
    }
}