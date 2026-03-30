package com.taskplatform.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 积分账户信息VO
 */
@Data
@ApiModel(value = "积分账户信息", description = "用户积分账户的详细信息，包含可用积分、冻结积分、累计统计等")
public class PointsAccountVO {
    
    @ApiModelProperty(value = "用户ID", example = "1001", notes = "用户唯一标识")
    private Long userId;
    
    @ApiModelProperty(value = "用户昵称", example = "张三", notes = "用户昵称")
    private String nickname;
    
    @ApiModelProperty(value = "可用积分余额", example = "1250.00", notes = "当前可使用的积分数量，单位：分")
    private BigDecimal balance;
    
    @ApiModelProperty(value = "冻结积分余额", example = "300.00", notes = "已冻结不可使用的积分数量，单位：分")
    private BigDecimal frozenBalance;
    
    @ApiModelProperty(value = "累计充值", example = "5000.00", notes = "历史累计充值金额，单位：元")
    private BigDecimal totalRecharge;
    
    @ApiModelProperty(value = "累计提现", example = "2000.00", notes = "历史累计提现金额，单位：元")
    private BigDecimal totalWithdraw;
    
    @ApiModelProperty(value = "累计转入", example = "1000.00", notes = "历史累计从其他用户转入的积分，单位：分")
    private BigDecimal totalTransferIn;
    
    @ApiModelProperty(value = "累计转出", example = "500.00", notes = "历史累计转给其他用户的积分，单位：分")
    private BigDecimal totalTransferOut;
    
    @ApiModelProperty(value = "账户状态", example = "1", notes = "0-冻结，1-正常，冻结时无法进行积分操作")
    private Integer status;
    
    @ApiModelProperty(value = "账户状态描述", example = "正常", notes = "账户状态的文字描述")
    private String statusDesc;
    
    @ApiModelProperty(value = "最后充值时间", example = "2026-03-20 14:30:00", notes = "最近一次充值成功的时间")
    private LocalDateTime lastRechargeTime;
    
    @ApiModelProperty(value = "最后充值时间字符串", example = "2026-03-20 14:30:00", notes = "格式化后的最后充值时间")
    private String lastRechargeTimeStr;
    
    @ApiModelProperty(value = "最后提现时间", example = "2026-03-19 10:15:00", notes = "最近一次提现成功的时间")
    private LocalDateTime lastWithdrawTime;
    
    @ApiModelProperty(value = "最后提现时间字符串", example = "2026-03-19 10:15:00", notes = "格式化后的最后提现时间")
    private String lastWithdrawTimeStr;
    
    @ApiModelProperty(value = "更新时间", example = "2026-03-20 15:30:00", notes = "账户信息最后更新时间")
    private LocalDateTime updateTime;
    
    @ApiModelProperty(value = "更新时间字符串", example = "2026-03-20 15:30:00", notes = "格式化后的更新时间")
    private String updateTimeStr;
    
    /**
     * 获取状态描述
     */
    public String getStatusDesc() {
        if (status == null) return "未知";
        return status == 1 ? "正常" : "冻结";
    }
    
    /**
     * 获取最后充值时间字符串
     */
    public String getLastRechargeTimeStr() {
        if (lastRechargeTime == null) return null;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return lastRechargeTime.format(formatter);
    }
    
    /**
     * 获取最后提现时间字符串
     */
    public String getLastWithdrawTimeStr() {
        if (lastWithdrawTime == null) return null;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return lastWithdrawTime.format(formatter);
    }
    
    /**
     * 获取更新时间字符串
     */
    public String getUpdateTimeStr() {
        if (updateTime == null) return null;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return updateTime.format(formatter);
    }
}