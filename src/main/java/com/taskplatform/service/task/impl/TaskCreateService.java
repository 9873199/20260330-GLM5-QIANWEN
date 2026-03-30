package com.taskplatform.service.task.impl;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.taskplatform.common.constant.RedisConstants;
import com.taskplatform.dto.CreateTaskRequest;
import com.taskplatform.entity.Task;
import com.taskplatform.entity.User;
import com.taskplatform.exception.BusinessException;
import com.taskplatform.mapper.TaskMapper;
import com.taskplatform.mapper.UserMapper;
import com.taskplatform.service.PointsService;
import com.taskplatform.service.task.assembler.TaskAssembler;
import com.taskplatform.vo.TaskVO;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 任务创建服务
 * 职责：处理任务创建相关的业务逻辑
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TaskCreateService {
    
    private final TaskMapper taskMapper;
    private final UserMapper userMapper;
    private final TaskValidationService validationService;
    private final TaskAssembler taskAssembler;
    private final PointsService pointsService;
    
    /**
     * 创建任务
     */
    @Transactional(rollbackFor = Exception.class)
    public TaskVO createTask(Long userId, CreateTaskRequest request) {
        getUserOrThrow(userId);
        
        // 参数校验
        validationService.validateCreateTask(request);
        
        // 解析开始时间
        LocalDateTime startTime = parseStartTime(request.getStartTime());
        
        // 校验时间冲突
        validationService.validateTimeConflict(userId, startTime, null, "create");
        
        // 构建任务对象
        Task task = buildTask(userId, request, startTime);
        
        // 保存任务
        taskMapper.insert(task);
        
        /*
         * pointsService.freezePoints( userId, task.getId(), null, // amount 为 null，表示从参数表获取默认值 3, // freezeType: 3-发布任务
         * "发布任务冻结积分" // 添加 remark 参数 );
         */
        
        log.info("任务创建成功 - taskId: {}, publisherId: {}, 当前人数: 1/{}", 
            task.getId(), userId, task.getMaxParticipants());
        
        return taskAssembler.toVO(task);
    }
    
    private User getUserOrThrow(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return user;
    }
    
    private LocalDateTime parseStartTime(String startTimeStr) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return LocalDateTime.parse(startTimeStr, formatter);
    }
    
    private Task buildTask(Long userId, CreateTaskRequest request, LocalDateTime startTime) {
        Task task = new Task();
        task.setTaskNo(generateTaskNo());
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setTaskType(request.getTaskType());  // 设置任务类型
        task.setPublisherId(userId);
        task.setRewardAmount(request.getRewardAmount());
        task.setStatus(0);
        
        // 初始化参与人数
        task.setMaxParticipants(RedisConstants.TASK_DEFAULT_MAX_PARTICIPANTS);
        task.setCurrentParticipants(1);
        
        // 位置信息
        task.setLongitude(request.getLongitude());
        task.setLatitude(request.getLatitude());
        task.setProvince(request.getProvince());
        task.setCity(request.getCity());
        task.setDistrict(request.getDistrict());
        
        // 联系方式
        task.setTel(request.getTel());
        
        // 图片
        if (request.getPhotos() != null && !request.getPhotos().isEmpty()) {
            task.setPhotos(request.getPhotos());
        }
        
        // 时间
        task.setStartTime(startTime);
        task.setEndTime(startTime);
        
        task.setShopName(request.getShopName());
        task.setAddress(request.getAddress());
        
        return task;
    }
    
    private String generateTaskNo() {
        return "TASK" + System.currentTimeMillis() + 
               cn.hutool.core.util.IdUtil.fastSimpleUUID().substring(0, 4).toUpperCase();
    }
}