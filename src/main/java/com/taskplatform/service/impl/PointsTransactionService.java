package com.taskplatform.service.impl;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.taskplatform.entity.PointsTransaction;
import com.taskplatform.entity.User;
import com.taskplatform.mapper.PointsTransactionMapper;
import com.taskplatform.mapper.UserMapper;
import com.taskplatform.util.OrderNoUtil;
import com.taskplatform.vo.PointsTransactionVO;

import lombok.RequiredArgsConstructor;

/**
 * 积分交易服务
 * 处理积分交易流水的创建和查询
 */
@Service
@RequiredArgsConstructor
public class PointsTransactionService {

    private final PointsTransactionMapper pointsTransactionMapper;
    private final UserMapper userMapper;

    /**
     * 创建交易流水
     *
     * @param userId 用户ID
     * @param bizType 业务类型
     * @param bizId 业务ID
     * @param amount 变动金额
     * @param beforeBalance 变动前余额
     * @param beforeFrozen 变动前冻结金额
     * @param afterBalance 变动后余额
     * @param afterFrozen 变动后冻结金额
     * @param remark 备注
     * @return 交易流水
     */
    public PointsTransaction createTransaction(Long userId, Integer bizType, String bizId,
                                                BigDecimal amount, BigDecimal beforeBalance,
                                                BigDecimal beforeFrozen, BigDecimal afterBalance,
                                                BigDecimal afterFrozen, String remark) {
        PointsTransaction transaction = new PointsTransaction();
        transaction.setTransactionNo(OrderNoUtil.generateTransactionNo());
        transaction.setUserId(userId);
        transaction.setBizType(bizType);
        transaction.setBizId(bizId);
        transaction.setAmount(amount);
        transaction.setBeforeBalance(beforeBalance);
        transaction.setAfterBalance(afterBalance);
        transaction.setBeforeFrozen(beforeFrozen);
        transaction.setAfterFrozen(afterFrozen);
        transaction.setStatus(1);
        transaction.setRemark(remark);
        transaction.setVersion(0);
        pointsTransactionMapper.insert(transaction);
        return transaction;
    }

    /**
     * 获取用户交易记录
     *
     * @param userId 用户ID
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 交易记录列表
     */
    public List<PointsTransactionVO> getTransactions(Long userId, Integer pageNum, Integer pageSize) {
        Page<PointsTransaction> page = new Page<>(pageNum, pageSize);

        Page<PointsTransaction> transactionPage = pointsTransactionMapper.selectPage(page,
            new LambdaQueryWrapper<PointsTransaction>()
                .eq(PointsTransaction::getUserId, userId)
                .orderByDesc(PointsTransaction::getCreateTime));

        return transactionPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    /**
     * 根据ID查询交易记录
     *
     * @param id 交易ID
     * @return 交易流水
     */
    public PointsTransaction getTransactionById(Long id) {
        return pointsTransactionMapper.selectById(id);
    }

    /**
     * 转换为VO
     *
     * @param transaction 交易流水
     * @return 交易流水VO
     */
    public PointsTransactionVO convertToVO(PointsTransaction transaction) {
        if (transaction == null) {
            return null;
        }

        PointsTransactionVO vo = new PointsTransactionVO();
        BeanUtils.copyProperties(transaction, vo);
        vo.setBizTypeDesc(getBizTypeDesc(transaction.getBizType()));

        // 查询对方用户信息
        if (transaction.getTargetUserId() != null) {
            User targetUser = userMapper.selectById(transaction.getTargetUserId());
            if (targetUser != null) {
                vo.setTargetUserNickname(targetUser.getNickname());
            }
        }

        return vo;
    }

    /**
     * 获取业务类型描述
     *
     * @param bizType 业务类型
     * @return 描述
     */
    private String getBizTypeDesc(Integer bizType) {
        switch (bizType) {
            case 1: return "充值";
            case 2: return "提现";
            case 3: return "冻结";
            case 4: return "解冻";
            case 5: return "互转";
            case 6: return "任务奖励";
            default: return "未知";
        }
    }
}
