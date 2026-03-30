package com.taskplatform.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.taskplatform.common.constant.RedisConstants;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 任务实体类
 */
@Data
@TableName("task")
public class Task {
    
    /** 任务ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 任务编号 */
    private String taskNo;
    
    /** 任务标题 */
    private String title;
    
    /** 任务描述 */
    private String description;
    
    /** 任务类型：从字典表获取，如 hongzhongfei, dahuzi, sichuan 等 */
    private String taskType;
    
    /** 发布者ID */
    private Long publisherId;
    
    /** 接受者ID */
    private Long receiverId;
    
    /** 最大参与人数，默认4人 */
    private Integer maxParticipants;
    
    /** 当前参与人数 */
    private Integer currentParticipants;
    
    /** 任务状态：0-待接单(召集中)，1-进行中，2-已完成，3-已取消，4-已满员 */
    private Integer status;
    
    /** 任务金额 */
    private BigDecimal rewardAmount;
    
    /** 任务开始时间 */
    private LocalDateTime startTime;
    
    /** 任务截止时间（等于开始时间） */
    private LocalDateTime endTime;
    
    /** 经度 */
    private Double longitude;
    
    /** 纬度 */
    private Double latitude;
    
    /** 省份 */
    private String province;
    
    /** 城市 */
    private String city;
    
    /** 区县 */
    private String district;
    
    /** 店铺名称 */
    private String shopName;
    
    /** 详细地址 */
    private String address;
    
    /** 联系电话 */
    private String tel;
    
    /** 任务图片，多个用逗号分隔 */
    private String photos;
    
    /** 组局成功时间 */
    private LocalDateTime groupSuccessTime;
    
    /** 是否锁定：0-未锁定，1-已锁定（满员后自动锁定） */
    private Integer isLocked;
    
    /** 锁定时间 */
    private LocalDateTime lockTime;
    
    /** 任务完成时间 */
    private LocalDateTime completeTime;
    
    /** 浏览次数 */
    private Integer viewCount;
    
    /** 申请人数 */
    private Integer applyCount;
    
    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    /** 逻辑删除：0-未删除，1-已删除 */
    @TableLogic
    private Integer deleted;
    
    // ========== 非数据库字段 ==========
    
    /** 距离（用于查询返回） */
    @TableField(exist = false)
    private Double distance;
    
    /** 任务状态描述 */
    @TableField(exist = false)
    private String taskStatus;
    
    /** 参与类型：publish-我发布的，join-我加入的 */
    @TableField(exist = false)
    private String participateType;
    
    /**
     * 获取还差几人
     */
    public Integer getNeedParticipants() {
        Integer safeCurrent = currentParticipants != null ? currentParticipants : 0;
        Integer safeMax = maxParticipants != null ? maxParticipants : 0;
        int need = safeMax - safeCurrent;
        return need > 0 ? need : 0;
    }
    
    /**
     * 初始化参与人数（创建任务时）
     */
    public void initParticipants() {
        this.currentParticipants = 1;
        this.maxParticipants = RedisConstants.TASK_DEFAULT_MAX_PARTICIPANTS;
    }
    
    /**
     * 增加参与人数
     */
    public void increaseParticipants() {
        if (this.currentParticipants == null) {
            this.currentParticipants = 0;
        }
        this.currentParticipants++;
    }
    
    /**
     * 减少参与人数
     */
    public void decreaseParticipants() {
        if (this.currentParticipants != null && this.currentParticipants > 0) {
            this.currentParticipants--;
        }
    }
    
    /**
     * 判断是否已满员
     */
    public boolean isFull() {
        return currentParticipants != null && 
               maxParticipants != null && 
               currentParticipants >= maxParticipants;
    }
    
    /**
     * 判断是否已锁定
     */
    public boolean isLocked() {
        return isLocked != null && isLocked == 1;
    }
}