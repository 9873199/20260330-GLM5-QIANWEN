package com.taskplatform.util;

import com.taskplatform.entity.Task;
import com.taskplatform.entity.User;
import com.taskplatform.exception.BusinessException;
import com.taskplatform.mapper.TaskMapper;
import com.taskplatform.mapper.UserMapper;
import com.taskplatform.service.SysParamService;

/**
 * Utility class for chat validation operations
 */
public class ChatValidationUtil {
    
    /**
     * Validate chat functionality is enabled
     */
    public static void validateChatEnabled(SysParamService sysParamService) {
        Boolean chatEnabled = sysParamService.getBooleanParam("chat.enabled", true);
        if (!chatEnabled) {
            throw new BusinessException("Chat functionality is currently disabled");
        }
    }
    
    /**
     * Validate user exists
     */
    public static User validateUserExists(UserMapper userMapper, Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("User does not exist");
        }
        return user;
    }
    
    /**
     * Validate task exists
     */
    public static Task validateTaskExists(TaskMapper taskMapper, Long taskId) {
        Task task = taskMapper.selectById(taskId);
        if (task == null) {
            throw new BusinessException("Task does not exist");
        }
        return task;
    }
}