package com.taskplatform.vo;

import lombok.Data;

/**
 * 任务参与者信息VO
 */
@Data
public class TaskParticipantInfoVO {
    
    /** 用户ID */
    private Long userId;
    
    /** 用户昵称 */
    private String nickname;
    
    /** 用户头像 */
    private String avatar;
    
    /** 用户性别：0-未知，1-男，2-女 */
    private Integer gender;
    
    /** 用户性别描述 */
    private String genderDesc;
    
    /** 手机号（已脱敏，中间四位隐藏） */
    private String phone;
    
    /** 座位位置：north-北，south-南，west-西，east-东 */
    private String seatPosition;
    
    /** 座位位置描述 */
    private String seatPositionDesc;
    
    /** 座位索引：0-北，1-东，2-南，3-西 */
    private Integer seatIndex;
    
    /** 加入时间 */
    private String joinTime;
    
    /** 是否发布者 */
    private Boolean isPublisher;
}