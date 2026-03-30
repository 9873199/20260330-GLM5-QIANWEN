package com.taskplatform.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 任务信息VO
 */
@Data
@ApiModel(value = "任务信息", description = "任务列表和详情返回的信息")
public class TaskVO {
    
    // ========== 基础信息 ==========
    @ApiModelProperty(value = "任务ID", example = "1001")
    private Long id;
    
    @ApiModelProperty(value = "任务编号", example = "TASK20260321001")
    private String taskNo;
    
    @ApiModelProperty(value = "任务标题", example = "四人麻将")
    private String title;
    
    @ApiModelProperty(value = "任务描述", example = "周末打麻将，缺三人")
    private String description;
    
    @ApiModelProperty(value = "任务类型", example = "sichuan")
    private String taskType;
    
    @ApiModelProperty(value = "任务类型名称", example = "四川麻将")
    private String taskTypeName;
    
    // ========== 发布者信息 ==========
    @ApiModelProperty(value = "发布者ID", example = "1001")
    private Long publisherId;
    
    @ApiModelProperty(value = "发布者昵称", example = "张三")
    private String publisherName;
    
    @ApiModelProperty(value = "发布者头像", example = "https://example.com/avatar.jpg")
    private String publisherAvatar;
    
    // ========== 接受者信息 ==========
    @ApiModelProperty(value = "接受者ID", example = "1002")
    private Long receiverId;
    
    @ApiModelProperty(value = "接受者昵称", example = "李四")
    private String receiverName;
    
    @ApiModelProperty(value = "接受者头像", example = "https://example.com/avatar2.jpg")
    private String receiverAvatar;
    
    // ========== 任务状态 ==========
    @ApiModelProperty(value = "基础状态码", example = "0", notes = "0-召集中，1-进行中，2-已完成，3-已取消，4-已满员")
    private Integer status;
    
    @ApiModelProperty(value = "基础状态描述", example = "召集中")
    private String statusDesc;
    
    @ApiModelProperty(value = "时间状态码", example = "WAITING", notes = "WAITING-等待开始，PLAYING-游戏中，ENDED-游戏结束")
    private String timeStatus;
    
    @ApiModelProperty(value = "时间状态描述", example = "等待开始")
    private String timeStatusDesc;
    
    @ApiModelProperty(value = "综合显示状态", example = "召集中")
    private String displayStatus;
    
    @ApiModelProperty(value = "还差几人", example = "3")
    private Integer needParticipants;
    
    @ApiModelProperty(value = "是否锁定", example = "0", notes = "0-未锁定，1-已锁定")
    private Integer isLocked;
    
    // ========== 参与人数 ==========
    @ApiModelProperty(value = "最大参与人数", example = "4")
    private Integer maxParticipants;
    
    @ApiModelProperty(value = "当前参与人数", example = "1")
    private Integer currentParticipants;
    
    // ========== 金额信息 ==========
    @ApiModelProperty(value = "任务金额", example = "100.00")
    private BigDecimal rewardAmount;
    
    // ========== 时间信息 ==========
    @ApiModelProperty(value = "开始时间", example = "2026-03-21T14:00:00")
    private LocalDateTime startTime;
    
    @ApiModelProperty(value = "开始时间字符串", example = "2026-03-21 14:00")
    private String startTimeStr;
    
    @ApiModelProperty(value = "结束时间", example = "2026-03-21T14:00:00")
    private LocalDateTime endTime;
    
    @ApiModelProperty(value = "结束时间字符串", example = "2026-03-21 14:00")
    private String endTimeStr;
    
    @ApiModelProperty(value = "创建时间", example = "2026-03-20T10:30:00")
    private LocalDateTime createTime;
    
    @ApiModelProperty(value = "创建时间字符串", example = "2026-03-20 10:30")
    private String createTimeStr;
    
    // ========== 位置信息 ==========
    @ApiModelProperty(value = "经度", example = "116.397428")
    private Double longitude;
    
    @ApiModelProperty(value = "纬度", example = "39.90923")
    private Double latitude;
    
    @ApiModelProperty(value = "省份", example = "北京市")
    private String province;
    
    @ApiModelProperty(value = "城市", example = "北京市")
    private String city;
    
    @ApiModelProperty(value = "区县", example = "朝阳区")
    private String district;
    
    @ApiModelProperty(value = "店铺名称", example = "开心棋牌室")
    private String shopName;
    
    @ApiModelProperty(value = "详细地址", example = "朝阳区xxx路123号")
    private String address;
    
    @ApiModelProperty(value = "联系电话", example = "13800138000")
    private String tel;
    
    @ApiModelProperty(value = "距离", example = "1.2", notes = "与查询位置的距离，单位公里")
    private Double distance;
    
    // ========== 图片信息 ==========
    @ApiModelProperty(value = "图片URL字符串", example = "http://example.com/1.jpg,http://example.com/2.jpg")
    private String photos;
    
    @ApiModelProperty(value = "图片列表", example = "[\"http://example.com/1.jpg\", \"http://example.com/2.jpg\"]")
    private List<String> photoList;
    
    // ========== 统计信息 ==========
    @ApiModelProperty(value = "浏览次数", example = "128")
    private Integer viewCount;
    
    @ApiModelProperty(value = "申请人数", example = "5")
    private Integer applyCount;
    
    // ========== 参与类型 ==========
    @ApiModelProperty(value = "参与类型", example = "publish", notes = "publish-我发布的，join-我加入的")
    private String participateType;
    
    @ApiModelProperty(value = "参与类型描述", example = "我发布的")
    private String participateTypeDesc;
    
    // ========== 辅助方法 ==========
    
    /**
     * 判断是否可申请
     * 
     * @return true-可申请，false-不可申请
     */
    public boolean isApplicable() {
        // 修复空指针异常：对 null 值进行安全处理
        Integer safeStatus = status != null ? status : -1;
        Integer safeCurrent = currentParticipants != null ? currentParticipants : 0;
        Integer safeMax = maxParticipants != null ? maxParticipants : 0;
        Integer safeLocked = isLocked != null ? isLocked : 0;
        
        return safeStatus == 0 && 
               safeCurrent < safeMax &&
               safeLocked != 1;
    }
    
    /**
     * 判断是否已满员
     * 
     * @return true-已满员，false-未满员
     */
    public boolean isFull() {
        Integer safeCurrent = currentParticipants != null ? currentParticipants : 0;
        Integer safeMax = maxParticipants != null ? maxParticipants : 0;
        return safeCurrent >= safeMax;
    }
    
    /**
     * 判断是否已锁定
     * 
     * @return true-已锁定，false-未锁定
     */
    public boolean isLocked() {
        return isLocked != null && isLocked == 1;
    }
    
    /**
     * 获取距离显示文本
     */
    public String getDistanceDisplay() {
        if (distance == null) return null;
        if (distance < 1) {
            return String.format("%.0f米", distance * 1000);
        } else {
            return String.format("%.2f公里", distance);
        }
    }
    
    /**
     * 获取开始时间字符串
     */
    public String getStartTimeStr() {
        if (startTime != null) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            return startTime.format(formatter);
        }
        return null;
    }
    
    /**
     * 获取结束时间字符串
     */
    public String getEndTimeStr() {
        if (endTime != null) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            return endTime.format(formatter);
        }
        return null;
    }
    
    /**
     * 获取创建时间字符串
     */
    public String getCreateTimeStr() {
        if (createTime != null) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            return createTime.format(formatter);
        }
        return null;
    }
}