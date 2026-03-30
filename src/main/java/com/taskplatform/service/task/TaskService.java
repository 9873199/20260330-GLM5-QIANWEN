package com.taskplatform.service.task;

import java.time.LocalDateTime;
import java.util.List;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.taskplatform.dto.CreateTaskRequest;
import com.taskplatform.dto.JoinTaskRequest;
import com.taskplatform.vo.TaskDetailVO;
import com.taskplatform.vo.TaskVO;

/**
 * 任务服务接口
 * 定义任务相关的所有业务操作
 */
public interface TaskService {
    
    /**
     * 创建任务
     */
    TaskVO createTask(Long userId, CreateTaskRequest request);
    
    /**
     * 分页查询任务列表
     */
    Page<TaskVO> getTaskList(Integer pageNum, Integer pageSize, 
                             Double longitude, Double latitude,
                             String province, String city, String district,
                             Integer status);
    
    /**
     * 获取附近任务
     */
    List<TaskVO> getNearbyTasks(Double longitude, Double latitude, Double radius, Integer status);
    
    /**
     * 分页查询用户参与的所有任务
     */
    Page<TaskVO> getUserParticipatedTasks(Integer pageNum, Integer pageSize, 
                                          Long userId, String participateType);
    
    /**
     * 获取任务详情
     */
    TaskVO getTaskDetail(Long taskId);
    
    /**
     * 更新任务状态
     */
    void updateTaskStatus(Long userId, Long taskId, Integer status);
    
    /**
     * 接受申请
     */
    void acceptApplication(Long taskId, Long applicantId, Long publisherId);
    
    /**
     * 完成任务
     */
    void completeTask(Long taskId, Long userId);
    
    /**
     * 取消任务
     */
    void cancelTask(Long taskId, Long userId);
    
    /**
     * 计算与任务的距离
     */
    Double calculateDistanceToTask(Long taskId, Double userLng, Double userLat);
    
    /**
     * 查询用户指定时间段的任务
     * 
     * @param userId 用户ID
     * @param startTime 开始时间
     * @return 任务列表
     */
    List<TaskVO> getUserTasksByTime(Long userId, LocalDateTime startTime);
    
    /**
     * 获取任务详情（增强版，包含参与者信息）
     * 
     * @param taskId 任务ID
     * @return 任务详情（含参与者信息）
     */
    TaskDetailVO getTaskDetailEnhanced(Long taskId);
    
    /**
     * 参与者退出任务（仅在任务未组队完成前可退出）
     * 
     * @param userId 用户ID（退出的用户）
     * @param taskId 任务ID
     */
    void quitTask(Long userId, Long taskId);
    
    /**
     * 申请加入任务（带座位选择）
     * 
     * @param userId 用户ID
     * @param request 加入任务请求（包含座位信息）
     */
    void applyTaskWithSeat(Long userId, JoinTaskRequest request);
}