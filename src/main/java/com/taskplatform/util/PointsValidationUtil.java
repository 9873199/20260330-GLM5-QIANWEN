package com.taskplatform.util;

import com.taskplatform.dto.WithdrawRequest;
import com.taskplatform.entity.PointsAccount;
import com.taskplatform.entity.User;
import com.taskplatform.exception.BusinessException;
import com.taskplatform.mapper.PointsAccountMapper;
import com.taskplatform.mapper.PointsTransactionMapper;
import com.taskplatform.mapper.UserMapper;
import com.taskplatform.service.SysParamService;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 积分验证工具类
 */
public class PointsValidationUtil {

    /**
     * 校验提现请求
     */
    public static void validateWithdrawRequest(Long userId, WithdrawRequest request, 
                                              SysParamService sysParamService, 
                                              PointsTransactionMapper pointsTransactionMapper,
                                              PointsAccountMapper pointsAccountMapper,
                                              UserMapper userMapper) {
        // 检查最小提现金额
        BigDecimal minAmount = sysParamService.getDecimalParam("points.withdraw.min.amount", new BigDecimal("10"));
        if (request.getAmount().compareTo(minAmount) < 0) {
            throw new BusinessException("提现金额不能小于" + minAmount);
        }

        // 检查最大提现金额
        BigDecimal maxAmount = sysParamService.getDecimalParam("points.withdraw.max.amount", new BigDecimal("5000"));
        if (request.getAmount().compareTo(maxAmount) > 0) {
            throw new BusinessException("提现金额不能大于" + maxAmount);
        }

        // 检查每日提现限额
        BigDecimal dailyLimit = sysParamService.getDecimalParam("points.withdraw.daily.limit", new BigDecimal("5000"));
        BigDecimal todayWithdraw = pointsTransactionMapper.getTodayWithdrawTotal(userId);
        if (todayWithdraw.add(request.getAmount()).compareTo(dailyLimit) > 0) {
            throw new BusinessException("今日提现金额已达上限（" + dailyLimit + "元）");
        }

        // 检查充值后等待时间
        PointsAccount account = pointsAccountMapper.selectById(userId);
        if (account != null && account.getLastRechargeTime() != null) {
            Integer waitHours = sysParamService.getIntegerParam("points.recharge.withdraw.hours", 24);
            LocalDateTime canWithdrawTime = account.getLastRechargeTime().plusHours(waitHours);

            if (LocalDateTime.now().isBefore(canWithdrawTime)) {
                throw new BusinessException("充值后" + waitHours + "小时内不能提现");
            }
        }

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 这里需要根据提现方式验证账号
        // 简单示例：假设支付宝账号就是手机号
        if (request.getWithdrawType() == 2 && !request.getAccount().equals(user.getPhone())) {
            throw new BusinessException("提现账号必须与注册手机号一致");
        }
    }

    /**
     * 校验转账金额
     */
    public static void validateTransferRequest(Long userId, BigDecimal amount, SysParamService sysParamService) {
        BigDecimal minAmount = sysParamService.getDecimalParam("points.transfer.min.amount", new BigDecimal("1"));
        BigDecimal maxAmount = sysParamService.getDecimalParam("points.transfer.max.amount", new BigDecimal("500"));

        if (amount.compareTo(minAmount) < 0) {
            throw new BusinessException("单笔转账金额不能小于" + minAmount);
        }
        if (amount.compareTo(maxAmount) > 0) {
            throw new BusinessException("单笔转账金额不能大于" + maxAmount);
        }
    }

    /**
     * 校验每日转账限额
     */
    public static void validateDailyTransferLimit(Long userId, BigDecimal amount, 
                                                 SysParamService sysParamService,
                                                 PointsTransactionMapper pointsTransactionMapper) {
        Integer dailyCount = sysParamService.getIntegerParam("points.transfer.daily.count", 10);
        BigDecimal dailyAmount = sysParamService.getDecimalParam("points.transfer.daily.amount", new BigDecimal("1000"));

        BigDecimal todayTransferTotal = pointsTransactionMapper.getTodayTransferTotal(userId);
        int todayTransferCount = pointsTransactionMapper.getTodayTransferCount(userId);

        if (todayTransferCount >= dailyCount) {
            throw new BusinessException("今日转账次数已达上限（" + dailyCount + "次）");
        }
        if (todayTransferTotal.add(amount).compareTo(dailyAmount) > 0) {
            throw new BusinessException("今日转账金额已达上限（" + dailyAmount + "元）");
        }
    }
}