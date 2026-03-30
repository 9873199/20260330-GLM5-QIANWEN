package com.taskplatform.util;

import com.taskplatform.service.DictService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.time.LocalDateTime;

/**
 * 任务状态工具类
 * 从字典表获取任务状态描述
 */
@Component
@RequiredArgsConstructor
public class TaskStatusUtil {
    
    private final DictService dictService;
    
    private static TaskStatusUtil instance;
    
    @PostConstruct
    public void init() {
        instance = this;
    }
    
    /**
     * 获取任务状态描述（静态方法）
     * 
     * @param status 状态码
     * @return 状态描述
     */
    public static String getStatusDesc(Integer status) {
        if (status == null) {
            return "未知";
        }
        return instance.dictService.getDictLabel("task_status", String.valueOf(status));
    }
    
    /**
     * 获取任务状态描述（实例方法）
     * 
     * @param status 状态码
     * @return 状态描述
     */
    public String getStatusDescInstance(Integer status) {
        if (status == null) {
            return "未知";
        }
        return dictService.getDictLabel("task_status", String.valueOf(status));
    }
    
    /**
     * 获取完整的任务状态描述（包含满员判断）
     * 
     * @param status 状态码
     * @param currentParticipants 当前参与人数
     * @param maxParticipants 最大参与人数
     * @return 状态描述
     */
    public static String getFullStatusDesc(Integer status, Integer currentParticipants, Integer maxParticipants) {
        // 先判断是否满员
        if (currentParticipants != null && maxParticipants != null && currentParticipants >= maxParticipants) {
            return "已满员";
        }
        return getStatusDesc(status);
    }
    
    /**
     * 获取基于时间的任务状态
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 时间状态枚举
     */
    public static TimeStatus getTimeStatus(LocalDateTime startTime, LocalDateTime endTime) {
        LocalDateTime now = LocalDateTime.now();
        
        if (startTime == null) {
            return TimeStatus.UNKNOWN;
        }
        
        if (now.isBefore(startTime)) {
            return TimeStatus.WAITING;
        } else if (endTime != null && now.isAfter(endTime)) {
            return TimeStatus.ENDED;
        } else {
            return TimeStatus.PLAYING;
        }
    }
    
    /**
     * 获取基于时间的任务状态码
     */
    public static String getTimeStatusCode(LocalDateTime startTime, LocalDateTime endTime) {
        return getTimeStatus(startTime, endTime).getCode();
    }
    
    /**
     * 获取基于时间的任务状态描述
     */
    public static String getTimeStatusDesc(LocalDateTime startTime, LocalDateTime endTime) {
        TimeStatus status = getTimeStatus(startTime, endTime);
        return instance.dictService.getDictLabel("task_time_status", status.getCode());
    }
    
    /**
     * 获取完整的任务显示状态
     * 结合基础状态和时间状态，并考虑满员锁定
     * 
     * @param baseStatus 基础状态码
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param currentParticipants 当前参与人数
     * @param maxParticipants 最大参与人数
     * @param isLocked 是否锁定（Integer类型：0-未锁定，1-已锁定）
     * @return 显示状态描述
     */
    public static String getDisplayStatus(Integer baseStatus, LocalDateTime startTime, 
                                          LocalDateTime endTime, Integer currentParticipants, 
                                          Integer maxParticipants, Integer isLocked) {
        
        // 1. 如果任务已满员且锁定，直接返回"已满员(锁定)"
        if (isLocked != null && isLocked == 1) {
            return "已满员(锁定)";
        }
        
        // 2. 如果任务已完成或取消，直接返回基础状态
        if (baseStatus == 2 || baseStatus == 3) {
            return getStatusDesc(baseStatus);
        }
        
        // 3. 根据时间返回状态
        TimeStatus timeStatus = getTimeStatus(startTime, endTime);
        switch (timeStatus) {
            case WAITING:
                return "等待开始";
            case PLAYING:
                return "游戏中";
            case ENDED:
                return "游戏结束";
            default:
                return getStatusDesc(baseStatus);
        }
    }
    
    /**
     * 时间状态枚举
     */
    public enum TimeStatus {
        WAITING("WAITING", "等待开始"),
        PLAYING("PLAYING", "游戏中"),
        ENDED("ENDED", "游戏结束"),
        UNKNOWN("UNKNOWN", "未知");
        
        private final String code;
        private final String desc;
        
        TimeStatus(String code, String desc) {
            this.code = code;
            this.desc = desc;
        }
        
        public String getCode() {
            return code;
        }
        
        public String getDesc() {
            return desc;
        }
    }
}