package com.taskplatform.service.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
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
import com.taskplatform.mapper.PointsAccountMapper;
import com.taskplatform.mapper.PointsTransactionMapper;
import com.taskplatform.mapper.RechargeOrderMapper;
import com.taskplatform.mapper.TaskFreezeRecordMapper;
import com.taskplatform.mapper.UserMapper;
import com.taskplatform.mapper.WithdrawOrderMapper;
import com.taskplatform.service.MessageService;
import com.taskplatform.service.PointsService;
import com.taskplatform.service.SysParamService;
import com.taskplatform.util.RedisUtils;
import com.taskplatform.vo.PointsAccountVO;
import com.taskplatform.vo.PointsTransactionVO;

import cn.hutool.core.util.IdUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 积分服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PointsServiceImpl implements PointsService {
    
    private final PointsAccountMapper pointsAccountMapper;
    private final PointsTransactionMapper pointsTransactionMapper;
    private final TaskFreezeRecordMapper taskFreezeRecordMapper;
    private final RechargeOrderMapper rechargeOrderMapper;
    private final WithdrawOrderMapper withdrawOrderMapper;
    private final UserMapper userMapper;
    private final SysParamService sysParamService;
    private final MessageService messageService;
    private final RedisUtils redisUtils;
    
    private static final String TRANSFER_LOCK_KEY = "points:transfer:lock:";
    private static final String RECHARGE_LOCK_KEY = "points:recharge:lock:";
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public PointsTransactionVO createRecharge(Long userId, RechargeRequest request) {
        // 参数校验
        if (request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("充值金额必须大于0");
        }
        
        // 生成订单号
        String orderNo = generateOrderNo("RE");
        
        // 创建充值订单
        RechargeOrder order = new RechargeOrder();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setAmount(request.getAmount());
        order.setPoints(request.getAmount()); // 1:1 兑换积分
        order.setPaymentType(request.getPaymentType());
        order.setPaymentStatus(0); // 待支付
        order.setExpireTime(LocalDateTime.now().plusMinutes(30));
        
        rechargeOrderMapper.insert(order);
        
        log.info("创建充值订单成功 - userId: {}, orderNo: {}, amount: {}", userId, orderNo, request.getAmount());
        
        // TODO: 调用支付网关获取支付链接
        // String payUrl = paymentService.createPayUrl(order);
        
        PointsTransactionVO vo = new PointsTransactionVO();
        vo.setTransactionNo(orderNo);
        vo.setBizType(1);
        vo.setAmount(request.getAmount());
        vo.setStatus(0);
        return vo;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handlePaymentCallback(String outTradeNo, String paymentType, String notifyData) {
        // 分布式锁，防止重复回调
        String lockKey = RECHARGE_LOCK_KEY + outTradeNo;
        Boolean locked = redisUtils.setIfAbsent(lockKey, "1", 30);
        if (!locked) {
            log.warn("充值回调正在处理中 - outTradeNo: {}", outTradeNo);
            return;
        }
        
        try {
            // 查询订单
            RechargeOrder order = rechargeOrderMapper.selectOne(
                new LambdaQueryWrapper<RechargeOrder>()
                    .eq(RechargeOrder::getOrderNo, outTradeNo)
                    .or()
                    .eq(RechargeOrder::getOutTradeNo, outTradeNo));
            
            if (order == null) {
                log.error("充值订单不存在 - outTradeNo: {}", outTradeNo);
                return;
            }
            
            // 检查订单状态
            if (order.getPaymentStatus() == 1) {
                log.info("充值订单已处理 - orderNo: {}", order.getOrderNo());
                return;
            }
            
            // 更新订单
            order.setPaymentStatus(1);
            order.setOutTradeNo(outTradeNo);
            order.setNotifyData(notifyData);
            order.setNotifyTime(LocalDateTime.now());
            rechargeOrderMapper.updateById(order);
            
            // 增加用户积分
            addPoints(order.getUserId(), order.getPoints(), 1, order.getOrderNo(), 
                "充值", order.getAmount());
            
            log.info("充值成功 - userId: {}, amount: {}, points: {}", 
                order.getUserId(), order.getAmount(), order.getPoints());
            
        } finally {
            redisUtils.delete(lockKey);
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public PointsTransactionVO createWithdraw(Long userId, WithdrawRequest request) {
        // 1. 参数校验
        validateWithdrawRequest(userId, request);
        
        // 2. 生成订单号
        String orderNo = generateOrderNo("WD");
        
        // 3. 创建提现订单
        WithdrawOrder order = new WithdrawOrder();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setAmount(request.getAmount());
        order.setPoints(request.getAmount()); // 1:1 消耗积分
        order.setWithdrawType(request.getWithdrawType());
        order.setAccount(request.getAccount());
        order.setAccountName(request.getAccountName());
        order.setStatus(0); // 处理中
        
        withdrawOrderMapper.insert(order);
        
        // 4. 冻结积分
        freezePoints(userId, null, request.getAmount(), 2, "提现冻结");
        
        log.info("创建提现订单成功 - userId: {}, orderNo: {}, amount: {}", userId, orderNo, request.getAmount());
        
        PointsTransactionVO vo = new PointsTransactionVO();
        vo.setTransactionNo(orderNo);
        vo.setBizType(2);
        vo.setAmount(request.getAmount().negate());
        vo.setStatus(0);
        return vo;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void processWithdraw(Long withdrawOrderId, Integer status, String remark) {
        // 查询订单
        WithdrawOrder order = withdrawOrderMapper.selectById(withdrawOrderId);
        if (order == null) {
            throw new BusinessException("提现订单不存在");
        }
        
        if (order.getStatus() != 0) {
            log.info("提现订单已处理 - orderNo: {}", order.getOrderNo());
            return;
        }
        
        if (status == 1) { // 提现成功
            // 扣减冻结积分
            PointsAccount account = pointsAccountMapper.selectByUserIdForUpdate(order.getUserId());
            if (account == null) {
                throw new BusinessException("账户不存在");
            }
            
            BigDecimal beforeFrozen = account.getFrozenBalance();
            account.subtractFrozenBalance(order.getPoints());
            
            int updateCount = pointsAccountMapper.update(account, new LambdaQueryWrapper<PointsAccount>()
                    .eq(PointsAccount::getId, account.getId())
                    .eq(PointsAccount::getVersion, account.getVersion() - 1));
            
            if (updateCount == 0) {
                throw new BusinessException("账户已被修改，请重试");
            }
            
            // 记录流水
            createTransaction(
                    order.getUserId(), 2, order.getOrderNo(), 
                    order.getPoints().negate(), account.getBalance(), 
                    beforeFrozen, account.getBalance(), 
                    account.getFrozenBalance(), "提现成功"  // 现在有9个参数
                );
            
            // 更新累计提现
            account.setTotalWithdraw(account.getTotalWithdraw().add(order.getAmount()));
            account.setLastWithdrawTime(LocalDateTime.now());
            pointsAccountMapper.updateById(account);
            
            order.setStatus(1);
            
        } else { // 提现失败
            // 解冻积分
            unfreezePoints(order.getUserId(), null, order.getPoints(), "提现失败解冻");
            order.setStatus(2);
        }
        
        order.setRemark(remark);
        withdrawOrderMapper.updateById(order);
        
        // 发送站内消息
        String title = status == 1 ? "提现成功" : "提现失败";
        String content = status == 1 ? 
            String.format("您提现 %.2f 元已成功到账", order.getAmount()) :
            String.format("您提现 %.2f 元失败，原因：%s", order.getAmount(), remark);
        
        messageService.sendSystemMessage(order.getUserId(), title, content, "withdraw", order.getId());
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public PointsTransactionVO transfer(Long fromUserId, TransferRequest request) {
        // 分布式锁，防止并发转账
        String lockKey = TRANSFER_LOCK_KEY + Math.min(fromUserId, request.getTargetUserId()) + "_" 
            + Math.max(fromUserId, request.getTargetUserId());
        Boolean locked = redisUtils.setIfAbsent(lockKey, "1", 5);
        if (!locked) {
            throw new BusinessException("操作太频繁，请稍后重试");
        }
        
        try {
            // 1. 检查互转功能是否开启
            Boolean transferEnabled = sysParamService.getBooleanParam("points.transfer.enabled", false);
            if (!transferEnabled) {
                throw new BusinessException("积分互转功能暂未开放");
            }
            
            // 2. 防止自己转自己
            if (fromUserId.equals(request.getTargetUserId())) {
                throw new BusinessException("不能给自己转账");
            }
            
            // 3. 检查金额限制
            validateTransferAmount(request.getAmount());
            
            // 4. 检查今日次数和金额限制
            validateDailyTransferLimit(fromUserId, request.getAmount());
            
            // 5. 获取账户（带行锁，按ID顺序加锁防止死锁）
            PointsAccount fromAccount = getAccountWithLock(fromUserId);
            PointsAccount toAccount = getAccountWithLock(request.getTargetUserId());
            
            // 6. 检查余额
            if (!fromAccount.hasEnoughBalance(request.getAmount())) {
                throw new BusinessException("积分不足，当前可用积分：" + fromAccount.getBalance());
            }
            
            // 7. 记录变动前余额
            BigDecimal fromBeforeBalance = fromAccount.getBalance();
            BigDecimal fromBeforeFrozen = fromAccount.getFrozenBalance();
            BigDecimal toBeforeBalance = toAccount.getBalance();
            BigDecimal toBeforeFrozen = toAccount.getFrozenBalance();
            
            // 8. 更新账户
            fromAccount.subtractBalance(request.getAmount());
            toAccount.addBalance(request.getAmount());
            
            // 9. 乐观锁更新
            updateAccountWithVersion(fromAccount);
            updateAccountWithVersion(toAccount);
            
            // 10. 创建转出流水
            PointsTransaction fromTransaction = createTransaction(
                fromUserId, 5, null, request.getAmount().negate(),
                fromBeforeBalance, fromBeforeFrozen, fromAccount.getBalance(), 
                fromAccount.getFrozenBalance(), request.getRemark()
            );
            fromTransaction.setTargetUserId(request.getTargetUserId());
            pointsTransactionMapper.updateById(fromTransaction);
            
            // 11. 创建转入流水
            PointsTransaction toTransaction = createTransaction(
                request.getTargetUserId(), 5, null, request.getAmount(),
                toBeforeBalance, toBeforeFrozen, toAccount.getBalance(),
                toAccount.getFrozenBalance(), "来自用户" + fromUserId
            );
            toTransaction.setTargetUserId(fromUserId);
            pointsTransactionMapper.updateById(toTransaction);
            
            // 12. 更新累计转账
            fromAccount.setTotalTransferOut(fromAccount.getTotalTransferOut().add(request.getAmount()));
            toAccount.setTotalTransferIn(toAccount.getTotalTransferIn().add(request.getAmount()));
            pointsAccountMapper.updateById(fromAccount);
            pointsAccountMapper.updateById(toAccount);
            
            log.info("转账成功 - fromUserId: {}, toUserId: {}, amount: {}", 
                fromUserId, request.getTargetUserId(), request.getAmount());
            
            return convertToVO(fromTransaction);
            
        } finally {
            redisUtils.delete(lockKey);
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public PointsTransactionVO freezePoints(Long userId, Long taskId, BigDecimal amount, 
                                             Integer freezeType, String remark) {
        // 获取参数表配置的冻结金额
        if (amount == null) {
            if (freezeType == 3) { // 发布任务
                amount = sysParamService.getDecimalParam("points.task.create.freeze", new BigDecimal("100"));
            } else if (freezeType == 4) { // 加入任务
                amount = sysParamService.getDecimalParam("points.task.join.freeze", new BigDecimal("100"));
            } else {
                throw new BusinessException("无效的冻结类型");
            }
        }
        
        // 获取账户（带行锁）
        PointsAccount account = getAccountWithLock(userId);
        
        // 检查余额
        if (!account.hasEnoughBalance(amount)) {
            throw new BusinessException("积分不足，当前可用积分：" + account.getBalance());
        }
        
        // 记录变动前余额
        BigDecimal beforeBalance = account.getBalance();
        BigDecimal beforeFrozen = account.getFrozenBalance();
        
        // 更新账户
        account.subtractBalance(amount);
        account.addFrozenBalance(amount);
        
        updateAccountWithVersion(account);
        
        // 创建流水
        PointsTransaction transaction = createTransaction(
            userId, freezeType, taskId != null ? String.valueOf(taskId) : null,
            amount.negate(), beforeBalance, beforeFrozen, 
            account.getBalance(), account.getFrozenBalance(), remark
        );
        
        // 记录冻结记录
        if (taskId != null) {
            TaskFreezeRecord freezeRecord = new TaskFreezeRecord();
            freezeRecord.setTaskId(taskId);
            freezeRecord.setUserId(userId);
            freezeRecord.setPoints(amount);
            freezeRecord.setStatus(0);
            freezeRecord.setTransactionId(transaction.getId());
            taskFreezeRecordMapper.insert(freezeRecord);
        }
        
        return convertToVO(transaction);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PointsTransactionVO unfreezePoints(Long userId, Long taskId, BigDecimal amount, String remark) {
        // 查询冻结记录
        List<TaskFreezeRecord> freezeRecords = taskFreezeRecordMapper.selectList(
            new LambdaQueryWrapper<TaskFreezeRecord>()
                .eq(taskId != null, TaskFreezeRecord::getTaskId, taskId)
                .eq(TaskFreezeRecord::getUserId, userId)
                .eq(TaskFreezeRecord::getStatus, 0));
        
        if (freezeRecords.isEmpty()) {
            throw new BusinessException("未找到冻结记录");
        }
        
        // 获取账户（带行锁）
        PointsAccount account = getAccountWithLock(userId);
        
        // 记录变动前余额
        BigDecimal beforeBalance = account.getBalance();
        BigDecimal beforeFrozen = account.getFrozenBalance();
        
        // 计算总解冻金额
        BigDecimal totalUnfreeze = freezeRecords.stream()
            .map(TaskFreezeRecord::getPoints)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        if (amount != null && amount.compareTo(totalUnfreeze) < 0) {
            totalUnfreeze = amount;
        }
        
        // 更新账户
        account.addBalance(totalUnfreeze);
        account.subtractFrozenBalance(totalUnfreeze);
        
        updateAccountWithVersion(account);
        
        // 更新冻结记录状态
        for (TaskFreezeRecord record : freezeRecords) {
            record.setStatus(1);
            record.setUnfreezeTime(LocalDateTime.now());
            taskFreezeRecordMapper.updateById(record);
        }
        
        // 创建流水
        PointsTransaction transaction = createTransaction(
            userId, 4, taskId != null ? String.valueOf(taskId) : null,
            totalUnfreeze, beforeBalance, beforeFrozen,
            account.getBalance(), account.getFrozenBalance(), remark
        );
        
        return convertToVO(transaction);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void autoUnfreezePoints() {
        // 获取配置的解冻延迟时间
        Integer unfreezeHours = sysParamService.getIntegerParam("points.task.unfreeze.hours", 24);
        LocalDateTime unfreezeTime = LocalDateTime.now().minusHours(unfreezeHours);
        
        // 查询需要自动解冻的记录
        List<TaskFreezeRecord> records = taskFreezeRecordMapper.selectNeedUnfreeze(unfreezeTime);
        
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
    public void sendUnfreezeRemind() {
        // 获取配置的提醒时间
        Integer remindHours = sysParamService.getIntegerParam("points.task.remind.hours", 1);
        LocalDateTime remindTime = LocalDateTime.now().plusHours(remindHours);
        
        // 查询需要发送提醒的记录
        List<TaskFreezeRecord> records = taskFreezeRecordMapper.selectNeedRemind(remindTime);
        
        for (TaskFreezeRecord record : records) {
            try {
                // 发送站内消息
                String content = String.format(
                    "您参与的任务即将在%d小时后自动解冻积分，如有异议请及时处理", remindHours);
                
                messageService.sendSystemMessage(
                    record.getUserId(), 
                    "积分解冻提醒", 
                    content, 
                    "task", 
                    record.getTaskId()
                );
                
                // 更新提醒状态
                taskFreezeRecordMapper.updateRemindSent(record.getId());
                
                log.info("解冻提醒发送成功 - taskId: {}, userId: {}", record.getTaskId(), record.getUserId());
            } catch (Exception e) {
                log.error("解冻提醒发送失败 - taskId: {}, userId: {}", record.getTaskId(), record.getUserId(), e);
            }
        }
    }
    
    @Override
    public PointsAccountVO getPointsAccount(Long userId) {
        PointsAccount account = pointsAccountMapper.selectOne(
            new LambdaQueryWrapper<PointsAccount>().eq(PointsAccount::getUserId, userId));
        
        if (account == null) {
            account = createAccount(userId);
        }
        
        PointsAccountVO vo = new PointsAccountVO();
        BeanUtils.copyProperties(account, vo);
        
        // 查询用户信息
        User user = userMapper.selectById(userId);
        if (user != null) {
            vo.setNickname(user.getNickname());
        }
        
        return vo;
    }
    
    @Override
    public List<PointsTransactionVO> getPointsTransactions(Long userId, Integer pageNum, Integer pageSize) {
        Page<PointsTransaction> page = new Page<>(pageNum, pageSize);
        
        Page<PointsTransaction> transactionPage = pointsTransactionMapper.selectPage(page,
            new LambdaQueryWrapper<PointsTransaction>()
                .eq(PointsTransaction::getUserId, userId)
                .orderByDesc(PointsTransaction::getCreateTime));
        
        return transactionPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<PointsTransactionVO> getTaskFreezeRecords(Long taskId) {
        List<TaskFreezeRecord> records = taskFreezeRecordMapper.selectByTaskId(taskId);
        
        List<PointsTransactionVO> result = new ArrayList<>();
        for (TaskFreezeRecord record : records) {
            PointsTransaction transaction = pointsTransactionMapper.selectById(record.getTransactionId());
            if (transaction != null) {
                result.add(convertToVO(transaction));
            }
        }
        
        return result;
    }
    
    @Override
    public boolean hasEnoughPoints(Long userId, BigDecimal amount) {
        PointsAccount account = pointsAccountMapper.selectOne(
            new LambdaQueryWrapper<PointsAccount>().eq(PointsAccount::getUserId, userId));
        
        if (account == null) {
            return false;
        }
        
        return account.hasEnoughBalance(amount);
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
        
        // 修正：传入完整的9个参数
        PointsTransaction transaction = createTransaction(
            userId, bizType, bizId, amount, 
            beforeBalance, beforeFrozen, account.getBalance(), 
            account.getFrozenBalance(), remark  // 现在有9个参数了
        );
        
        // 更新累计充值
        if (bizType == 1) {
            account.setTotalRecharge(account.getTotalRecharge().add(relatedAmount != null ? relatedAmount : amount));
            account.setLastRechargeTime(LocalDateTime.now());
            pointsAccountMapper.updateById(account);
        }
        
        return transaction;
    }

    /**
     * 创建交易流水（完整9参数版本）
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
                .eq(PointsAccount::getVersion, account.getVersion() - 1));
        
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
    
    /**
     * 校验提现请求
     */
    private void validateWithdrawRequest(Long userId, WithdrawRequest request) {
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
        PointsAccount account = pointsAccountMapper.selectOne(
            new LambdaQueryWrapper<PointsAccount>().eq(PointsAccount::getUserId, userId));
        
        if (account != null && account.getLastRechargeTime() != null) {
            Integer waitHours = sysParamService.getIntegerParam("points.recharge.withdraw.hours", 24);
            LocalDateTime canWithdrawTime = account.getLastRechargeTime().plusHours(waitHours);
            
            if (LocalDateTime.now().isBefore(canWithdrawTime)) {
                throw new BusinessException("充值后" + waitHours + "小时内不能提现");
            }
        }
        
        // 验证账号与注册手机号是否一致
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
    private void validateTransferAmount(BigDecimal amount) {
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
    private void validateDailyTransferLimit(Long userId, BigDecimal amount) {
        int dailyCount = sysParamService.getIntegerParam("points.transfer.daily.limit.count", 10);
        BigDecimal dailyAmount = sysParamService.getDecimalParam("points.transfer.daily.limit.amount", new BigDecimal("1000"));
        
        BigDecimal todayTransferTotal = pointsTransactionMapper.getTodayTransferTotal(userId);
        int todayTransferCount = pointsTransactionMapper.getTodayTransferCount(userId);
        
        if (todayTransferCount >= dailyCount) {
            throw new BusinessException("今日转账次数已达上限（" + dailyCount + "次）");
        }
        if (todayTransferTotal.add(amount).compareTo(dailyAmount) > 0) {
            throw new BusinessException("今日转账金额已达上限（" + dailyAmount + "元）");
        }
    }
    
    /**
     * 转换为VO
     */
    private PointsTransactionVO convertToVO(PointsTransaction transaction) {
        if (transaction == null) {
            return null;
        }
        
        PointsTransactionVO vo = new PointsTransactionVO();
        BeanUtils.copyProperties(transaction, vo);
        
        // 设置业务类型描述
        switch (transaction.getBizType()) {
            case 1: vo.setBizTypeDesc("充值"); break;
            case 2: vo.setBizTypeDesc("提现"); break;
            case 3: vo.setBizTypeDesc("冻结"); break;
            case 4: vo.setBizTypeDesc("解冻"); break;
            case 5: vo.setBizTypeDesc("互转"); break;
            case 6: vo.setBizTypeDesc("任务奖励"); break;
            default: vo.setBizTypeDesc("未知");
        }
        
        // 查询对方用户信息
        if (transaction.getTargetUserId() != null) {
            User targetUser = userMapper.selectById(transaction.getTargetUserId());
            if (targetUser != null) {
                vo.setTargetUserNickname(targetUser.getNickname());
            }
        }
        
        return vo;
    }
}