package com.taskplatform.dto;

import java.math.BigDecimal;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

import lombok.Data;

@Data
public class CreateTaskRequest {
    
    /** 任务标题 */
    @NotBlank(message = "任务标题不能为空")
    private String title;
    
    /** 任务描述 */
    private String description;
    
    /** 任务类型：hongzhongfei-红中飞，dahuzi-大胡子，sichuan-四川麻将 */
    @NotBlank(message = "任务类型不能为空")
    private String taskType;
    
    /** 任务金额 */
    @NotNull(message = "任务金额不能为空")
    private BigDecimal rewardAmount;
    
    /** 任务开始时间（也是截止时间） */
    @NotBlank(message = "开始时间不能为空")
    private String startTime;
    
    /** 经度 */
    @NotNull(message = "经度不能为空")
    private Double longitude;
    
    /** 纬度 */
    @NotNull(message = "纬度不能为空")
    private Double latitude;
    
    /** 省份 */
    @NotBlank(message = "省份不能为空")
    private String province;
    
    /** 城市 */
    @NotBlank(message = "城市不能为空")
    private String city;
    
    /** 区县 */
    @NotBlank(message = "区县不能为空")
    private String district;
    
    /** 店铺名称 */
    private String shopName;
    
    /** 详细地址 */
    private String address;
    
    /** 任务图片列表 */
    private String photos;
    
    /** 联系电话 */
    private String tel;
    
}