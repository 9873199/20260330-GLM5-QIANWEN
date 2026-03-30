package com.taskplatform.vo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import lombok.Data;

/**
 * 任务详情VO（增强版）
 */
@Data
public class TaskDetailVO {
    
    // ========== 基础信息 ==========
    private Long id;
    private String taskNo;
    private String title;
    private String description;
    private String taskType;
    private String taskTypeName;
    
    // ========== 发布者信息 ==========
    private Long publisherId;
    private String publisherName;
    private String publisherAvatar;
    private Integer publisherGender;
    private String publisherGenderDesc;
    private String publisherPhone;
    
    // ========== 接受者信息 ==========
    private Long receiverId;
    private String receiverName;
    private String receiverAvatar;
    private Integer receiverGender;
    private String receiverGenderDesc;
    private String receiverPhone;
    
    // ========== 所有参与者列表 ==========
    private List<TaskParticipantInfoVO> participants;
    
    // ========== 任务状态 ==========
    private Integer status;                 // 基础状态码：0-召集中，1-进行中，2-已完成，3-已取消，4-已满员
    private String statusDesc;              // 基础状态描述
    private String timeStatus;              // 时间状态码：WAITING-等待开始，PLAYING-游戏中，ENDED-游戏结束
    private String timeStatusDesc;          // 时间状态描述
    private String displayStatus;           // 综合显示状态
    private Integer needParticipants;       // 还差几人
    private Integer isLocked;               // 是否锁定：0-未锁定，1-已锁定
    
    // ========== 参与人数 ==========
    private Integer maxParticipants;
    private Integer currentParticipants;
    
    // ========== 金额信息 ==========
    private BigDecimal rewardAmount;
    
    // ========== 时间信息 ==========
    private LocalDateTime startTime;
    @SuppressWarnings("unused")
    private String startTimeStr;
    private LocalDateTime endTime;
    @SuppressWarnings("unused")
    private String endTimeStr;
    private LocalDateTime createTime;
    @SuppressWarnings("unused")
    private String createTimeStr;
    private LocalDateTime completeTime;
    @SuppressWarnings("unused")
    private String completeTimeStr;
    private LocalDateTime groupSuccessTime;
    @SuppressWarnings("unused")
    private String groupSuccessTimeStr;
    
    // ========== 位置信息 ==========
    private Double longitude;
    private Double latitude;
    private String province;
    private String city;
    private String district;
    private String shopName;
    private String address;
    private String tel;
    
    // ========== 图片信息 ==========
    private String photos;
    private List<String> photoList;
    
    // ========== 统计信息 ==========
    private Integer viewCount;
    
    // ========== 时间格式化方法 ==========
    public String getStartTimeStr() {
        if (startTime != null) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            return startTime.format(formatter);
        }
        return null;
    }
    
    public String getEndTimeStr() {
        if (endTime != null) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            return endTime.format(formatter);
        }
        return null;
    }
    
    public String getCreateTimeStr() {
        if (createTime != null) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            return createTime.format(formatter);
        }
        return null;
    }
    
    public String getCompleteTimeStr() {
        if (completeTime != null) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            return completeTime.format(formatter);
        }
        return null;
    }
    
    public String getGroupSuccessTimeStr() {
        if (groupSuccessTime != null) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            return groupSuccessTime.format(formatter);
        }
        return null;
    }
}