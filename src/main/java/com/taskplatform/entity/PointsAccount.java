package com.taskplatform.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户积分账户实体类
 */
@Data
@TableName("user_points_account")
public class PointsAccount {
    
    /** 账户ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /** 用户ID */
    private Long userId;
    
    /** 可用积分余额 */
    private BigDecimal balance;
    
    /** 冻结积分余额 */
    private BigDecimal frozenBalance;
    
    /** 累计充值 */
    private BigDecimal totalRecharge;
    
    /** 累计提现 */
    private BigDecimal totalWithdraw;
    
    /** 累计转入 */
    private BigDecimal totalTransferIn;
    
    /** 累计转出 */
    private BigDecimal totalTransferOut;
    
    /** 乐观锁版本号 */
    @Version
    private Integer version;
    
    /** 状态：0-冻结，1-正常 */
    private Integer status;
    
    /** 最后充值时间 */
    private LocalDateTime lastRechargeTime;
    
    /** 最后提现时间 */
    private LocalDateTime lastWithdrawTime;
    
    /** 创建时间 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    /** 更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    /**
     * 增加可用余额
     */
    public void addBalance(BigDecimal amount) {
        if (this.balance == null) {
            this.balance = BigDecimal.ZERO;
        }
        this.balance = this.balance.add(amount);
    }
    
    /**
     * 减少可用余额
     */
    public void subtractBalance(BigDecimal amount) {
        if (this.balance == null) {
            this.balance = BigDecimal.ZERO;
        }
        this.balance = this.balance.subtract(amount);
    }
    
    /**
     * 增加冻结余额
     */
    public void addFrozenBalance(BigDecimal amount) {
        if (this.frozenBalance == null) {
            this.frozenBalance = BigDecimal.ZERO;
        }
        this.frozenBalance = this.frozenBalance.add(amount);
    }
    
    /**
     * 减少冻结余额
     */
    public void subtractFrozenBalance(BigDecimal amount) {
        if (this.frozenBalance == null) {
            this.frozenBalance = BigDecimal.ZERO;
        }
        this.frozenBalance = this.frozenBalance.subtract(amount);
    }
    
    /**
     * 检查可用余额是否足够
     */
    public boolean hasEnoughBalance(BigDecimal amount) {
        return this.balance != null && this.balance.compareTo(amount) >= 0;
    }
}