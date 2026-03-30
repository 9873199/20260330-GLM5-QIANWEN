package com.taskplatform.service.impl;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.taskplatform.entity.PointsAccount;
import com.taskplatform.mapper.PointsAccountMapper;

import lombok.RequiredArgsConstructor;

/**
 * 积分账户服务
 * 处理积分账户的查询和更新操作
 */
@Service
@RequiredArgsConstructor
public class PointsAccountService {

    private final PointsAccountMapper pointsAccountMapper;

    /**
     * 获取账户（带行锁）
     *
     * @param userId 用户ID
     * @return 积分账户
     */
    public PointsAccount getAccountWithLock(Long userId) {
        PointsAccount account = pointsAccountMapper.selectByUserIdForUpdate(userId);
        if (account == null) {
            account = createAccount(userId);
        }
        return account;
    }

    /**
     * 创建账户
     *
     * @param userId 用户ID
     * @return 新创建的账户
     */
    public PointsAccount createAccount(Long userId) {
        PointsAccount account = new PointsAccount();
        account.setUserId(userId);
        account.setBalance(BigDecimal.ZERO);
        account.setFrozenBalance(BigDecimal.ZERO);
        account.setTotalRecharge(BigDecimal.ZERO);
        account.setTotalWithdraw(BigDecimal.ZERO);
        account.setTotalTransferIn(BigDecimal.ZERO);
        account.setTotalTransferOut(BigDecimal.ZERO);
        account.setStatus(1);
        account.setVersion(0);
        pointsAccountMapper.insert(account);
        return account;
    }

    /**
     * 乐观锁更新账户
     *
     * @param account 账户对象
     */
    public void updateAccountWithVersion(PointsAccount account) {
        int updateCount = pointsAccountMapper.update(account, new LambdaQueryWrapper<PointsAccount>()
                .eq(PointsAccount::getId, account.getId())
                .eq(PointsAccount::getVersion, account.getVersion() - 1));

        if (updateCount == 0) {
            throw new com.taskplatform.exception.BusinessException("账户已被修改，请重试");
        }
    }
}
