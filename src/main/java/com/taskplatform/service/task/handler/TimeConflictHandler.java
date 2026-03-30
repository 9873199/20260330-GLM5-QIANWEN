package com.taskplatform.service.task.handler;

import com.taskplatform.exception.BusinessException;
import com.taskplatform.mapper.TaskMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 时间冲突处理器
 * 职责：专门处理时间冲突校验逻辑
 */
@Component
@RequiredArgsConstructor
public class TimeConflictHandler {
    
    private final TaskMapper taskMapper;
    
    /**
     * 校验用户在某时间段是否存在时间冲突
     */
    public void validate(Long userId, LocalDateTime startTime, 
                          Long excludeTaskId, String actionType) {
        if (userId == null) {
            throw new BusinessException("用户ID不能为空");
        }
        if (startTime == null) {
            throw new BusinessException("开始时间不能为空");
        }
        
        int conflictCount = taskMapper.countTimeConflictTasks(userId, startTime, excludeTaskId);
        
        if (conflictCount > 0) {
            throw new BusinessException(getErrorMessage(actionType));
        }
    }
    
    private String getErrorMessage(String actionType) {
        if ("create".equals(actionType)) {
            return "您在该时间段已有其他任务，不能重复发布";
        } else if ("apply".equals(actionType)) {
            return "您在该时间段已有其他任务，不能重复加入";
        } else if ("update".equals(actionType)) {
            return "修改后的时间段与您其他任务冲突";
        }
        return "您在该时间段已有其他任务，操作失败";
    }
}