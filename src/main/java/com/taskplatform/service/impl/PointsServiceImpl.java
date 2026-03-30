package com.taskplatform.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.taskplatform.dto.RechargeRequest;
import com.taskplatform.dto.TransferRequest;
import com.taskplatform.dto.WithdrawRequest;
import com.taskplatform.entity.*;
import com.taskplatform.exception.BusinessException;
import com.taskplatform.mapper.*;
import com.taskplatform.service.PointsService;
import com.taskplatform.service.SysParamService;
import com.taskplatform.util.JwtUtils;
import com.taskplatform.util.PointsConversionUtil;
import com.taskplatform.util.PointsValidationUtil;
import com.taskplatform.vo.PointsAccountVO;
import com.taskplatform.vo.PointsTransactionVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 积分服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PointsServiceImpl implements PointsService {

    private final PointsAccountMapper pointsAccountMapper;
    private final PointsTransactionMapper pointsTransactionMapper;
    private final SysParamService sysParamService;
    private final UserMapper userMapper;
    private final TaskFreezeRecordMapper taskFreezeRecordMapper;
    private final JwtUtils jwtUtils;

    @Override
    @Transactional
    public PointsTransactionVO createRecharge(Long userId, RechargeRequest request) {
        // 充值逻辑由支付系统处理，这里仅做记录
        throw new UnsupportedOperationException("充值功能由支付系统处理");
    }

    @Override
    @Transactional
    public void handlePaymentCallback(String outTradeNo, String paymentType, String notifyData) {
        // 支付回调处理逻辑
        log.info("处理支付回调: 订单号={}, 类型={}", outTradeNo, paymentType);
    }

    @Override
    @Transactional
    public PointsTransactionVO createWithdraw(Long userId, WithdrawRequest request) {
        PointsValidationUtil.validateWithdrawRequest(userId, request, sysParamService, pointsTransactionMapper, pointsAccountMapper, userMapper);

        PointsAccount account = getAccountWithLock(userId);

        if (account.getBalance().compareTo(request.getAmount()) < 0) {
            throw new BusinessException("余额不足");
        }

        // 扣减余额并增加冻结金额
        BigDecimal beforeBalance = account.getBalance();
        BigDecimal beforeFrozen = account.getFrozenBalance();

        account.setBalance(account.getBalance().subtract(request.getAmount()));
        account.setFrozenBalance(account.getFrozenBalance().add(request.getAmount()));
        updateAccountWithVersion(account);

        // 创建提现订单
        WithdrawOrder order = new WithdrawOrder();
        order.setUserId(userId);
        order.setAmount(request.getAmount());
        order.setWithdrawType(request.getWithdrawType());
        order.setAccount(request.getAccount());
        order.setRealName(request.getRealName());
        order.setStatus(0); // 待审核
        order.setRemark(request.getRemark());
        order.setVersion(0);
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());

        // 保存提现订单
        // 注意：这里应该有对应的withdrawOrderMapper，如果不存在需要添加

        // 创建交易流水
        PointsTransaction transaction = createTransaction(
                userId, 2, order.getId().toString(), request.getAmount(),
                beforeBalance, beforeFrozen, account.getBalance(), account.getFrozenBalance(),
                "提现申请"
        );

        log.info("提现申请成功 - userId: {}, amount: {}", userId, request.getAmount());
        return PointsConversionUtil.convertToVO(transaction, userMapper);
    }

    @Override
    @Transactional
    public void processWithdraw(Long withdrawOrderId, Integer status, String remark) {
        // 实现提现处理逻辑
        log.info("处理提现订单 - orderId: {}, status: {}", withdrawOrderId, status);
    }

    @Override
    @Transactional
    public PointsTransactionVO transfer(Long fromUserId, TransferRequest request) {
        PointsValidationUtil.validateTransferRequest(fromUserId, request.getAmount(), sysParamService);

        // 获取转出方账户
        PointsAccount fromAccount = getAccountWithLock(fromUserId);

        if (fromAccount.getBalance().compareTo(request.getAmount()) < 0) {
            throw new BusinessException("余额不足");
        }

        // 获取转入方账户
        PointsAccount toAccount = getAccountWithLock(request.getTargetUserId());

        // 校验每日转账限制
        PointsValidationUtil.validateDailyTransferLimit(fromUserId, request.getAmount(), sysParamService, pointsTransactionMapper);

        // 执行转账
        BigDecimal beforeFromBalance = fromAccount.getBalance();
        BigDecimal beforeFromFrozen = fromAccount.getFrozenBalance();
        BigDecimal beforeToBalance = toAccount.getBalance();
        BigDecimal beforeToFrozen = toAccount.getFrozenBalance();

        fromAccount.setBalance(fromAccount.getBalance().subtract(request.getAmount()));
        toAccount.setBalance(toAccount.getBalance().add(request.getAmount()));

        // 更新累计转账统计
        fromAccount.setTotalTransferOut(fromAccount.getTotalTransferOut().add(request.getAmount()));
        toAccount.setTotalTransferIn(toAccount.getTotalTransferIn().add(request.getAmount()));

        updateAccountWithVersion(fromAccount);
        updateAccountWithVersion(toAccount);

        // 创建转出方交易流水
        PointsTransaction outTransaction = createTransaction(
                fromUserId, 5, "transfer_out_" + System.currentTimeMillis(),
                request.getAmount().negate(), // 负数表示支出
                beforeFromBalance, beforeFromFrozen, fromAccount.getBalance(), fromAccount.getFrozenBalance(),
                "转账给用户" + request.getTargetUserId()
        );

        // 创建转入方交易流水
        PointsTransaction inTransaction = createTransaction(
                request.getTargetUserId(), 5, "transfer_in_" + System.currentTimeMillis(),
                request.getAmount(), // 正数表示收入
                beforeToBalance, beforeToFrozen, toAccount.getBalance(), toAccount.getFrozenBalance(),
                "收到用户" + fromUserId + "转账"
        );

        log.info("转账成功 - from: {}, to: {}, amount: {}", fromUserId, request.getTargetUserId(), request.getAmount());
        return PointsConversionUtil.convertToVO(outTransaction, userMapper);
    }

    @Override
    @Transactional
    public PointsTransactionVO freezePoints(Long userId, Long taskId, BigDecimal amount, Integer freezeType, String remark) {
        if (amount == null) {
            // 从参数表获取默认冻结金额
            amount = sysParamService.getDecimalParam("points.task.default.freeze.amount", new BigDecimal("10"));
        }

        PointsAccount account = getAccountWithLock(userId);

        if (account.getBalance().compareTo(amount) < 0) {
            throw new BusinessException("余额不足，无法冻结积分");
        }

        BigDecimal beforeBalance = account.getBalance();
        BigDecimal beforeFrozen = account.getFrozenBalance();

        account.setBalance(account.getBalance().subtract(amount));
        account.setFrozenBalance(account.getFrozenBalance().add(amount));
        updateAccountWithVersion(account);

        // 创建交易流水
        PointsTransaction transaction = createTransaction(
                userId, freezeType, taskId.toString(), amount.negate(), // 负数表示冻结
                beforeBalance, beforeFrozen, account.getBalance(), account.getFrozenBalance(),
                remark
        );

        // 创建任务冻结记录
        TaskFreezeRecord freezeRecord = new TaskFreezeRecord();
        freezeRecord.setUserId(userId);
        freezeRecord.setTaskId(taskId);
        freezeRecord.setPoints(amount);
        freezeRecord.setFreezeTime(LocalDateTime.now());
        freezeRecord.setUnfreezeTime(null);
        freezeRecord.setStatus(0); // 未解冻
        freezeRecord.setPoints(amount);
        freezeRecord.setVersion(0);
        taskFreezeRecordMapper.insert(freezeRecord);

        log.info("积分冻结成功 - userId: {}, taskId: {}, amount: {}", userId, taskId, amount);
        return PointsConversionUtil.convertToVO(transaction, userMapper);
    }

    @Override
    @Transactional
    public PointsTransactionVO unfreezePoints(Long userId, Long taskId, BigDecimal amount, String remark) {
        PointsAccount account = getAccountWithLock(userId);

        // 查询任务冻结记录
        TaskFreezeRecord freezeRecord = taskFreezeRecordMapper.selectOne(
                new LambdaQueryWrapper<TaskFreezeRecord>()
                        .eq(TaskFreezeRecord::getUserId, userId)
                        .eq(TaskFreezeRecord::getTaskId, taskId)
                        .eq(TaskFreezeRecord::getStatus, 0) // 未解冻
        );

        if (freezeRecord == null) {
            throw new BusinessException("未找到冻结记录");
        }

        // 如果amount为null，则解冻全部
        if (amount == null) {
            amount = freezeRecord.getPoints();
        } else {
            // 确保解冻金额不超过冻结金额
            if (amount.compareTo(freezeRecord.getPoints()) > 0) {
                throw new BusinessException("解冻金额不能超过冻结金额");
            }
        }

        BigDecimal beforeBalance = account.getBalance();
        BigDecimal beforeFrozen = account.getFrozenBalance();

        account.setBalance(account.getBalance().add(amount));
        account.setFrozenBalance(account.getFrozenBalance().subtract(amount));
        updateAccountWithVersion(account);

        // 创建交易流水
        PointsTransaction transaction = createTransaction(
                userId, 4, taskId.toString(), amount, // 正数表示解冻
                beforeBalance, beforeFrozen, account.getBalance(), account.getFrozenBalance(),
                remark
        );

        // 更新冻结记录状态
        freezeRecord.setPoints(freezeRecord.getPoints().subtract(amount));
        if (freezeRecord.getPoints().compareTo(BigDecimal.ZERO) <= 0) {
            freezeRecord.setStatus(1); // 已解冻
        }
        freezeRecord.setUnfreezeTime(LocalDateTime.now());
        taskFreezeRecordMapper.updateById(freezeRecord);

        log.info("积分解冻成功 - userId: {}, taskId: {}, amount: {}", userId, taskId, amount);
        return PointsConversionUtil.convertToVO(transaction, userMapper);
    }

    @Override
    @Transactional
    public void autoUnfreezePoints() {
        // 立即解冻已结束的任务（不再等待24小时）
        LocalDateTime currentTime = LocalDateTime.now();

        // 查询需要自动解冻的记录（任务结束时间早于当前时间）
        List<TaskFreezeRecord> records = taskFreezeRecordMapper.selectNeedUnfreeze(currentTime);

        for (TaskFreezeRecord record : records) {
            try {
                unfreezePoints(record.getUserId(), record.getTaskId(), null, "任务结束自动解冻");
                log.info("自动解冻成功 - taskId: {}, userId: {}", record.getTaskId(), record.getUserId());
            } catch (Exception e) {
                log.error("自动解冻失败 - taskId: {}, userId: {}", record.getTaskId(), record.getUserId(), e);
            }
        }
    }

    @Override
    @Transactional
    public void sendUnfreezeRemind() {
        // 获取解冻提醒时间（比如提前1小时提醒）
        Integer remindHours = sysParamService.getIntegerParam("points.task.unfreeze.remind.hours", 1);
        LocalDateTime remindTime = LocalDateTime.now().plusHours(remindHours);

        // 查询即将解冻的记录
        List<TaskFreezeRecord> records = taskFreezeRecordMapper.selectWillUnfreeze(remindTime);

        for (TaskFreezeRecord record : records) {
            log.info("积分解冻提醒 - taskId: {}, userId: {}, 预计解冻时间: {}", 
                     record.getTaskId(), record.getUserId(), record.getUnfreezeTime());
            // 可以在这里添加发送通知的逻辑
        }
    }

    @Override
    public PointsAccountVO getPointsAccount(Long userId) {
        PointsAccount account = pointsAccountMapper.selectOne(
                new LambdaQueryWrapper<PointsAccount>().eq(PointsAccount::getUserId, userId));

        if (account == null) {
            account = createAccount(userId);
        }

        return PointsConversionUtil.convertToAccountVO(account);
    }

    @Override
    public List<PointsTransactionVO> getPointsTransactions(Long userId, Integer pageNum, Integer pageSize) {
        // 查询用户的积分交易流水
        List<PointsTransaction> transactions = pointsTransactionMapper.selectByUserId(userId, pageNum, pageSize);
        return transactions.stream().map(transaction -> PointsConversionUtil.convertToVO(transaction, userMapper)).collect(Collectors.toList());
    }

    @Override
    public List<PointsTransactionVO> getTaskFreezeRecords(Long taskId) {
        // 查询任务相关的冻结记录
        List<PointsTransaction> transactions = pointsTransactionMapper.selectByBizIdAndType(taskId.toString(), 3);
        return transactions.stream().map(transaction -> PointsConversionUtil.convertToVO(transaction, userMapper)).collect(Collectors.toList());
    }

    @Override
    public boolean hasEnoughPoints(Long userId, BigDecimal amount) {
        PointsAccount account = pointsAccountMapper.selectOne(
                new LambdaQueryWrapper<PointsAccount>().eq(PointsAccount::getUserId, userId));
        
        return account != null && account.getBalance().compareTo(amount) >= 0;
    }

    /**
     * 增加积分
     */
    private PointsTransaction addPoints(Long userId, BigDecimal amount, Integer bizType,
                                        String bizId, String remark, BigDecimal relatedAmount) {
        PointsAccount account = getAccountWithLock(userId);

        BigDecimal beforeBalance = account.getBalance();
        BigDecimal beforeFrozen = account.getFrozenBalance();

        account.addBalance(amount);
        updateAccountWithVersion(account);

        PointsTransaction transaction = createTransaction(
                userId, bizType, bizId, amount,
                beforeBalance, beforeFrozen, account.getBalance(),
                account.getFrozenBalance(), remark
        );

        // 更新累计充值
        if (bizType == 1) {
            account.setTotalRecharge(account.getTotalRecharge().add(amount));
            account.setLastRechargeTime(LocalDateTime.now());
            updateAccountWithVersion(account);
        }

        return transaction;
    }

    /**
     * 创建交易流水
     */
    private PointsTransaction createTransaction(Long userId, Integer bizType, String bizId,
                                                BigDecimal amount, BigDecimal beforeBalance,
                                                BigDecimal beforeFrozen, BigDecimal afterBalance,
                                                BigDecimal afterFrozen, String remark) {
        PointsTransaction transaction = new PointsTransaction();
        transaction.setTransactionNo(generateTransactionNo());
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
        transaction.setCreateTime(LocalDateTime.now());
        pointsTransactionMapper.insert(transaction);
        return transaction;
    }

    /**
     * 创建账户
     */
    private PointsAccount createAccount(Long userId) {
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
     * 获取账户（带行锁）
     */
    private PointsAccount getAccountWithLock(Long userId) {
        PointsAccount account = pointsAccountMapper.selectByUserIdForUpdate(userId);
        if (account == null) {
            account = createAccount(userId);
        }
        return account;
    }

    /**
     * 乐观锁更新账户
     */
    private void updateAccountWithVersion(PointsAccount account) {
        int updateCount = pointsAccountMapper.update(account, new LambdaQueryWrapper<PointsAccount>()
                .eq(PointsAccount::getId, account.getId())
                .eq(PointsAccount::getVersion, account.getVersion()));

        if (updateCount == 0) {
            throw new BusinessException("账户已被修改，请重试");
        }
    }

    /**
     * 生成交易流水号
     */
    private String generateTransactionNo() {
        return "P" + System.currentTimeMillis() + IdUtil.fastSimpleUUID().substring(0, 4);
    }

    /**
     * 生成订单号
     */
    private String generateOrderNo(String prefix) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        return prefix + LocalDateTime.now().format(formatter) + IdUtil.fastSimpleUUID().substring(0, 4);
    }
}