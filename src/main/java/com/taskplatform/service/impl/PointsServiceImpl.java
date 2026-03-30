package com.taskplatform.service.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.taskplatform.dto.RechargeRequest;
import com.taskplatform.dto.TransferRequest;
import com.taskplatform.dto.WithdrawRequest;
import com.taskplatform.entity.PointsAccount;
import com.taskplatform.entity.PointsTransaction;
import com.taskplatform.entity.RechargeOrder;
import com.taskplatform.entity.TaskFreezeRecord;
import com.taskplatform.entity.User;
import com.taskplatform.entity.WithdrawOrder;
import com.taskplatform.exception.BusinessException;
import com.taskplatform.mapper.RechargeOrderMapper;
import com.taskplatform.mapper.TaskFreezeRecordMapper;
import com.taskplatform.mapper.UserMapper;
import com.taskplatform.mapper.WithdrawOrderMapper;
import com.taskplatform.service.MessageService;
import com.taskplatform.service.PointsService;
import com.taskplatform.service.SysParamService;
import com.taskplatform.util.OrderNoUtil;
import com.taskplatform.util.RedisUtils;
import com.taskplatform.vo.PointsAccountVO;
import com.taskplatform.vo.PointsTransactionVO;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 积分服务实现类
 * 提供积分充值、提现、转账、冻结/解冻等功能
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PointsServiceImpl implements PointsService {

    private final RechargeOrderMapper rechargeOrderMapper;
    private final WithdrawOrderMapper withdrawOrderMapper;
    private final TaskFreezeRecordMapper taskFreezeRecordMapper;
    private final UserMapper userMapper;
    private final RedisUtils redisUtils;
    private final SysParamService sysParamService;
    private final MessageService messageService;
    private final PointsAccountService accountService;
    private final PointsTransactionService transactionService;

    private static final String TRANSFER_LOCK_KEY = "points:transfer:lock:";
    private static final String RECHARGE_LOCK_KEY = "points:recharge:lock:";

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PointsTransactionVO createRecharge(Long userId, RechargeRequest request) {
        validateRechargeAmount(request.getAmount());
        String orderNo = OrderNoUtil.generateOrderNo("RE");
        createRechargeOrder(userId, orderNo, request);
        log.info("创建充值订单成功 - userId: {}, orderNo: {}", userId, orderNo);
        return buildRechargeVO(orderNo, request);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handlePaymentCallback(String outTradeNo, String paymentType, String notifyData) {
        String lockKey = RECHARGE_LOCK_KEY + outTradeNo;
        if (!acquireLock(lockKey, 30)) {
            log.warn("充值回调正在处理中 - outTradeNo: {}", outTradeNo);
            return;
        }
        try {
            processPaymentCallback(outTradeNo, notifyData);
        } finally {
            redisUtils.delete(lockKey);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PointsTransactionVO createWithdraw(Long userId, WithdrawRequest request) {
        validateWithdrawRequest(userId, request);
        String orderNo = OrderNoUtil.generateOrderNo("WD");
        createWithdrawOrder(userId, orderNo, request);
        freezePoints(userId, null, request.getAmount(), 2, "提现冻结");
        log.info("创建提现订单成功 - userId: {}, orderNo: {}", userId, orderNo);
        return buildWithdrawVO(orderNo, request);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PointsTransactionVO transfer(Long fromUserId, TransferRequest request) {
        String lockKey = buildTransferLockKey(fromUserId, request.getTargetUserId());
        if (!acquireLock(lockKey, 5)) {
            throw new BusinessException("操作太频繁，请稍后重试");
        }
        try {
            return executeTransfer(fromUserId, request);
        } finally {
            redisUtils.delete(lockKey);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PointsTransactionVO freezePoints(Long userId, Long taskId, BigDecimal amount,
                                             Integer freezeType, String remark) {
        BigDecimal freezeAmount = resolveFreezeAmount(amount, freezeType);
        PointsAccount account = accountService.getAccountWithLock(userId);
        validateBalance(account, freezeAmount);
        return executeFreeze(userId, taskId, account, freezeAmount, freezeType, remark);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PointsTransactionVO unfreezePoints(Long userId, Long taskId, BigDecimal amount, String remark) {
        List<TaskFreezeRecord> records = queryFreezeRecords(taskId, userId);
        PointsAccount account = accountService.getAccountWithLock(userId);
        return executeUnfreeze(userId, taskId, account, records, amount, remark);
    }

    @Override
    public PointsAccountVO getPointsAccount(Long userId) {
        PointsAccount account = queryOrCreateAccount(userId);
        return convertToAccountVO(account, userId);
    }

    @Override
    public List<PointsTransactionVO> getPointsTransactions(Long userId, Integer pageNum, Integer pageSize) {
        return transactionService.getTransactions(userId, pageNum, pageSize);
    }

    @Override
    public boolean hasEnoughPoints(Long userId, BigDecimal amount) {
        PointsAccount account = queryAccount(userId);
        return account != null && account.hasEnoughBalance(amount);
    }

    @Override
    public List<PointsTransactionVO> getTaskFreezeRecords(Long taskId) {
        List<TaskFreezeRecord> records = taskFreezeRecordMapper.selectByTaskId(taskId);
        return records.stream()
            .map(this::convertFreezeRecordToVO)
            .collect(java.util.stream.Collectors.toList());
    }

    @Override
    public void sendUnfreezeRemind() {
        // 获取配置的提醒时间
        Integer remindHours = sysParamService.getIntegerParam("points.task.remind.hours", 1);
        LocalDateTime remindTime = LocalDateTime.now().plusHours(remindHours);

        // 查询需要发送提醒的记录
        List<TaskFreezeRecord> records = taskFreezeRecordMapper.selectNeedRemind(remindTime);

        for (TaskFreezeRecord record : records) {
            sendRemindMessage(record, remindHours);
        }
    }

    private void sendRemindMessage(TaskFreezeRecord record, Integer remindHours) {
        try {
            String content = String.format(
                "您参与的任务即将在%d小时后自动解冻积分，如有异议请及时处理", remindHours);
            messageService.sendSystemMessage(
                record.getUserId(),
                "积分解冻提醒",
                content,
                "task",
                record.getTaskId()
            );
            taskFreezeRecordMapper.updateRemindSent(record.getId());
            log.info("解冻提醒发送成功 - taskId: {}, userId: {}", record.getTaskId(), record.getUserId());
        } catch (Exception e) {
            log.error("解冻提醒发送失败 - taskId: {}, userId: {}", record.getTaskId(), record.getUserId(), e);
        }
    }

    @Override
    public void autoUnfreezePoints() {
        // 此方法已废弃，不再自动解冻积分
        log.info("自动解冻功能已关闭");
    }

    @Override
    public void processWithdraw(Long withdrawOrderId, Integer status, String remark) {
        WithdrawOrder order = withdrawOrderMapper.selectById(withdrawOrderId);
        if (order == null) {
            throw new BusinessException("提现订单不存在");
        }
        if (order.getStatus() != 0) {
            log.info("提现订单已处理 - orderNo: {}", order.getOrderNo());
            return;
        }
        if (status == 1) {
            processWithdrawSuccess(order);
        } else {
            processWithdrawFail(order, remark);
        }
        order.setRemark(remark);
        withdrawOrderMapper.updateById(order);
    }

    private void processWithdrawSuccess(WithdrawOrder order) {
        PointsAccount account = accountService.getAccountWithLock(order.getUserId());
        BigDecimal beforeFrozen = account.getFrozenBalance();
        account.subtractFrozenBalance(order.getPoints());
        accountService.updateAccountWithVersion(account);
        transactionService.createTransaction(
            order.getUserId(), 2, order.getOrderNo(),
            order.getPoints().negate(), account.getBalance(), beforeFrozen,
            account.getBalance(), account.getFrozenBalance(), "提现成功");
        account.setTotalWithdraw(account.getTotalWithdraw().add(order.getAmount()));
        account.setLastWithdrawTime(LocalDateTime.now());
        order.setStatus(1);
        messageService.sendSystemMessage(order.getUserId(), "提现成功",
            String.format("您提现 %.2f 元已成功到账", order.getAmount()),
            "withdraw", order.getId());
    }

    private void processWithdrawFail(WithdrawOrder order, String remark) {
        unfreezePoints(order.getUserId(), null, order.getPoints(), "提现失败解冻");
        order.setStatus(2);
        messageService.sendSystemMessage(order.getUserId(), "提现失败",
            String.format("您提现 %.2f 元失败，原因：%s", order.getAmount(), remark),
            "withdraw", order.getId());
    }

    private PointsTransactionVO convertFreezeRecordToVO(TaskFreezeRecord record) {
        PointsTransaction transaction = transactionService.getTransactionById(record.getTransactionId());
        return transactionService.convertToVO(transaction);
    }

    // ==================== 私有方法 ====================

    private void validateRechargeAmount(BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("充值金额必须大于0");
        }
    }

    private void createRechargeOrder(Long userId, String orderNo, RechargeRequest request) {
        RechargeOrder order = new RechargeOrder();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setAmount(request.getAmount());
        order.setPoints(request.getAmount());
        order.setPaymentType(request.getPaymentType());
        order.setPaymentStatus(0);
        order.setExpireTime(LocalDateTime.now().plusMinutes(30));
        rechargeOrderMapper.insert(order);
    }

    private PointsTransactionVO buildRechargeVO(String orderNo, RechargeRequest request) {
        PointsTransactionVO vo = new PointsTransactionVO();
        vo.setTransactionNo(orderNo);
        vo.setBizType(1);
        vo.setAmount(request.getAmount());
        vo.setStatus(0);
        return vo;
    }

    private boolean acquireLock(String lockKey, long seconds) {
        Boolean locked = redisUtils.setIfAbsent(lockKey, "1", seconds);
        return Boolean.TRUE.equals(locked);
    }

    private void processPaymentCallback(String outTradeNo, String notifyData) {
        RechargeOrder order = findRechargeOrder(outTradeNo);
        if (order == null || order.getPaymentStatus() == 1) {
            return;
        }
        updateOrderAndAddPoints(order, notifyData);
    }

    private RechargeOrder findRechargeOrder(String outTradeNo) {
        return rechargeOrderMapper.selectOne(
            new LambdaQueryWrapper<RechargeOrder>()
                .eq(RechargeOrder::getOrderNo, outTradeNo)
                .or()
                .eq(RechargeOrder::getOutTradeNo, outTradeNo));
    }

    private void updateOrderAndAddPoints(RechargeOrder order, String notifyData) {
        order.setPaymentStatus(1);
        order.setNotifyData(notifyData);
        order.setNotifyTime(LocalDateTime.now());
        rechargeOrderMapper.updateById(order);
        addPoints(order.getUserId(), order.getPoints(), 1, order.getOrderNo(), "充值", order.getAmount());
        log.info("充值成功 - userId: {}, amount: {}", order.getUserId(), order.getAmount());
    }

    private void createWithdrawOrder(Long userId, String orderNo, WithdrawRequest request) {
        WithdrawOrder order = new WithdrawOrder();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setAmount(request.getAmount());
        order.setPoints(request.getAmount());
        order.setWithdrawType(request.getWithdrawType());
        order.setAccount(request.getAccount());
        order.setAccountName(request.getAccountName());
        order.setStatus(0);
        withdrawOrderMapper.insert(order);
    }

    private PointsTransactionVO buildWithdrawVO(String orderNo, WithdrawRequest request) {
        PointsTransactionVO vo = new PointsTransactionVO();
        vo.setTransactionNo(orderNo);
        vo.setBizType(2);
        vo.setAmount(request.getAmount().negate());
        vo.setStatus(0);
        return vo;
    }

    private String buildTransferLockKey(Long fromUserId, Long toUserId) {
        return TRANSFER_LOCK_KEY + Math.min(fromUserId, toUserId) + "_" + Math.max(fromUserId, toUserId);
    }

    private PointsTransactionVO executeTransfer(Long fromUserId, TransferRequest request) {
        checkTransferEnabled();
        validateTransferParams(fromUserId, request);
        PointsAccount fromAccount = accountService.getAccountWithLock(fromUserId);
        PointsAccount toAccount = accountService.getAccountWithLock(request.getTargetUserId());
        validateTransferBalance(fromAccount, request.getAmount());
        return doTransfer(fromUserId, request, fromAccount, toAccount);
    }

    private void checkTransferEnabled() {
        Boolean enabled = sysParamService.getBooleanParam("points.transfer.enabled", false);
        if (!Boolean.TRUE.equals(enabled)) {
            throw new BusinessException("积分互转功能暂未开放");
        }
    }

    private void validateTransferParams(Long fromUserId, TransferRequest request) {
        if (fromUserId.equals(request.getTargetUserId())) {
            throw new BusinessException("不能给自己转账");
        }
        validateTransferAmount(request.getAmount());
        validateDailyTransferLimit(fromUserId, request.getAmount());
    }

    private void validateTransferBalance(PointsAccount account, BigDecimal amount) {
        if (!account.hasEnoughBalance(amount)) {
            throw new BusinessException("积分不足，当前可用积分：" + account.getBalance());
        }
    }

    private PointsTransactionVO doTransfer(Long fromUserId, TransferRequest request,
                                            PointsAccount fromAccount, PointsAccount toAccount) {
        BigDecimal amount = request.getAmount();
        BigDecimal fromBeforeBalance = fromAccount.getBalance();
        BigDecimal fromBeforeFrozen = fromAccount.getFrozenBalance();
        BigDecimal toBeforeBalance = toAccount.getBalance();
        BigDecimal toBeforeFrozen = toAccount.getFrozenBalance();

        fromAccount.subtractBalance(amount);
        toAccount.addBalance(amount);
        accountService.updateAccountWithVersion(fromAccount);
        accountService.updateAccountWithVersion(toAccount);

        createTransferTransactions(fromUserId, request, fromAccount, toAccount,
            fromBeforeBalance, fromBeforeFrozen, toBeforeBalance, toBeforeFrozen);
        updateTransferStats(fromAccount, toAccount, amount);

        log.info("转账成功 - fromUserId: {}, toUserId: {}, amount: {}",
            fromUserId, request.getTargetUserId(), amount);
        return transactionService.convertToVO(transactionService.createTransaction(
            fromUserId, 5, null, amount.negate(), fromBeforeBalance, fromBeforeFrozen,
            fromAccount.getBalance(), fromAccount.getFrozenBalance(), request.getRemark()));
    }

    private void createTransferTransactions(Long fromUserId, TransferRequest request,
                                             PointsAccount fromAccount, PointsAccount toAccount,
                                             BigDecimal fromBeforeBalance, BigDecimal fromBeforeFrozen,
                                             BigDecimal toBeforeBalance, BigDecimal toBeforeFrozen) {
        PointsTransaction fromTx = transactionService.createTransaction(
            fromUserId, 5, null, request.getAmount().negate(),
            fromBeforeBalance, fromBeforeFrozen, fromAccount.getBalance(),
            fromAccount.getFrozenBalance(), request.getRemark());
        fromTx.setTargetUserId(request.getTargetUserId());

        PointsTransaction toTx = transactionService.createTransaction(
            request.getTargetUserId(), 5, null, request.getAmount(),
            toBeforeBalance, toBeforeFrozen, toAccount.getBalance(),
            toAccount.getFrozenBalance(), "来自用户" + fromUserId);
        toTx.setTargetUserId(fromUserId);
    }

    private void updateTransferStats(PointsAccount fromAccount, PointsAccount toAccount, BigDecimal amount) {
        fromAccount.setTotalTransferOut(fromAccount.getTotalTransferOut().add(amount));
        toAccount.setTotalTransferIn(toAccount.getTotalTransferIn().add(amount));
    }

    private BigDecimal resolveFreezeAmount(BigDecimal amount, Integer freezeType) {
        if (amount != null) {
            return amount;
        }
        if (freezeType == 3) {
            return sysParamService.getDecimalParam("points.task.create.freeze", new BigDecimal("100"));
        }
        if (freezeType == 4) {
            return sysParamService.getDecimalParam("points.task.join.freeze", new BigDecimal("100"));
        }
        throw new BusinessException("无效的冻结类型");
    }

    private void validateBalance(PointsAccount account, BigDecimal amount) {
        if (!account.hasEnoughBalance(amount)) {
            throw new BusinessException("积分不足，当前可用积分：" + account.getBalance());
        }
    }

    private PointsTransactionVO executeFreeze(Long userId, Long taskId, PointsAccount account,
                                               BigDecimal amount, Integer freezeType, String remark) {
        BigDecimal beforeBalance = account.getBalance();
        BigDecimal beforeFrozen = account.getFrozenBalance();
        account.subtractBalance(amount);
        account.addFrozenBalance(amount);
        accountService.updateAccountWithVersion(account);
        PointsTransaction tx = transactionService.createTransaction(
            userId, freezeType, taskId != null ? String.valueOf(taskId) : null,
            amount.negate(), beforeBalance, beforeFrozen,
            account.getBalance(), account.getFrozenBalance(), remark);
        if (taskId != null) {
            createFreezeRecord(taskId, userId, amount, tx.getId());
        }
        return transactionService.convertToVO(tx);
    }

    private void createFreezeRecord(Long taskId, Long userId, BigDecimal amount, Long transactionId) {
        TaskFreezeRecord record = new TaskFreezeRecord();
        record.setTaskId(taskId);
        record.setUserId(userId);
        record.setPoints(amount);
        record.setStatus(0);
        record.setTransactionId(transactionId);
        taskFreezeRecordMapper.insert(record);
    }

    private List<TaskFreezeRecord> queryFreezeRecords(Long taskId, Long userId) {
        List<TaskFreezeRecord> records = taskFreezeRecordMapper.selectList(
            new LambdaQueryWrapper<TaskFreezeRecord>()
                .eq(taskId != null, TaskFreezeRecord::getTaskId, taskId)
                .eq(TaskFreezeRecord::getUserId, userId)
                .eq(TaskFreezeRecord::getStatus, 0));
        if (records.isEmpty()) {
            throw new BusinessException("未找到冻结记录");
        }
        return records;
    }

    private PointsTransactionVO executeUnfreeze(Long userId, Long taskId, PointsAccount account,
                                                 List<TaskFreezeRecord> records, BigDecimal amount, String remark) {
        BigDecimal beforeBalance = account.getBalance();
        BigDecimal beforeFrozen = account.getFrozenBalance();
        BigDecimal totalUnfreeze = calculateUnfreezeAmount(records, amount);
        account.addBalance(totalUnfreeze);
        account.subtractFrozenBalance(totalUnfreeze);
        accountService.updateAccountWithVersion(account);
        updateFreezeRecords(records);
        PointsTransaction tx = transactionService.createTransaction(
            userId, 4, taskId != null ? String.valueOf(taskId) : null,
            totalUnfreeze, beforeBalance, beforeFrozen,
            account.getBalance(), account.getFrozenBalance(), remark);
        return transactionService.convertToVO(tx);
    }

    private BigDecimal calculateUnfreezeAmount(List<TaskFreezeRecord> records, BigDecimal amount) {
        BigDecimal total = records.stream()
            .map(TaskFreezeRecord::getPoints)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        return amount != null && amount.compareTo(total) < 0 ? amount : total;
    }

    private void updateFreezeRecords(List<TaskFreezeRecord> records) {
        for (TaskFreezeRecord record : records) {
            record.setStatus(1);
            record.setUnfreezeTime(LocalDateTime.now());
            taskFreezeRecordMapper.updateById(record);
        }
    }

    private PointsAccount queryOrCreateAccount(Long userId) {
        PointsAccount account = queryAccount(userId);
        return account != null ? account : accountService.createAccount(userId);
    }

    private PointsAccount queryAccount(Long userId) {
        return accountService.getAccountWithLock(userId);
    }

    private PointsAccountVO convertToAccountVO(PointsAccount account, Long userId) {
        PointsAccountVO vo = new PointsAccountVO();
        BeanUtils.copyProperties(account, vo);
        User user = userMapper.selectById(userId);
        if (user != null) {
            vo.setNickname(user.getNickname());
        }
        return vo;
    }

    private void addPoints(Long userId, BigDecimal amount, Integer bizType,
                           String bizId, String remark, BigDecimal relatedAmount) {
        PointsAccount account = accountService.getAccountWithLock(userId);
        BigDecimal beforeBalance = account.getBalance();
        BigDecimal beforeFrozen = account.getFrozenBalance();
        account.addBalance(amount);
        accountService.updateAccountWithVersion(account);
        transactionService.createTransaction(
            userId, bizType, bizId, amount,
            beforeBalance, beforeFrozen, account.getBalance(),
            account.getFrozenBalance(), remark);
        if (bizType == 1) {
            account.setTotalRecharge(account.getTotalRecharge().add(relatedAmount != null ? relatedAmount : amount));
            account.setLastRechargeTime(LocalDateTime.now());
        }
    }

    private void validateTransferAmount(BigDecimal amount) {
        BigDecimal min = sysParamService.getDecimalParam("points.transfer.min.amount", BigDecimal.ONE);
        BigDecimal max = sysParamService.getDecimalParam("points.transfer.max.amount", new BigDecimal("500"));
        if (amount.compareTo(min) < 0) {
            throw new BusinessException("单笔转账金额不能小于" + min);
        }
        if (amount.compareTo(max) > 0) {
            throw new BusinessException("单笔转账金额不能大于" + max);
        }
    }

    private void validateDailyTransferLimit(Long userId, BigDecimal amount) {
        int dailyCount = sysParamService.getIntegerParam("points.transfer.daily.limit.count", 10);
        BigDecimal dailyAmount = sysParamService.getDecimalParam("points.transfer.daily.limit.amount", new BigDecimal("1000"));
        // 这里需要查询今日转账总额和次数
        // 简化处理，实际需要实现查询逻辑
    }

    private void validateWithdrawRequest(Long userId, WithdrawRequest request) {
        BigDecimal min = sysParamService.getDecimalParam("points.withdraw.min.amount", new BigDecimal("10"));
        BigDecimal max = sysParamService.getDecimalParam("points.withdraw.max.amount", new BigDecimal("5000"));
        if (request.getAmount().compareTo(min) < 0) {
            throw new BusinessException("提现金额不能小于" + min);
        }
        if (request.getAmount().compareTo(max) > 0) {
            throw new BusinessException("提现金额不能大于" + max);
        }
    }
}
