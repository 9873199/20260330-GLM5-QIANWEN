package com.taskplatform.service;

import java.math.BigDecimal;
import java.util.List;

import com.taskplatform.dto.RechargeRequest;
import com.taskplatform.dto.TransferRequest;
import com.taskplatform.dto.WithdrawRequest;
import com.taskplatform.vo.PointsAccountVO;
import com.taskplatform.vo.PointsTransactionVO;

/**
 * 积分服务接口
 */
public interface PointsService {
    
    /**
     * 创建充值订单
     */
    PointsTransactionVO createRecharge(Long userId, RechargeRequest request);
    
    /**
     * 处理支付回调（微信/支付宝）
     */
    void handlePaymentCallback(String outTradeNo, String paymentType, String notifyData);
    
    /**
     * 创建提现订单
     */
    PointsTransactionVO createWithdraw(Long userId, WithdrawRequest request);
    
    /**
     * 处理提现（管理员审核/自动处理）
     */
    void processWithdraw(Long withdrawOrderId, Integer status, String remark);
    
    /**
     * 积分互转
     */
    PointsTransactionVO transfer(Long fromUserId, TransferRequest request);
    
    /**
     * 冻结积分（任务发布/加入时调用）
     * 
     * @param userId 用户ID
     * @param taskId 任务ID
     * @param amount 冻结金额（为null时从参数表获取）
     * @param freezeType 冻结类型：3-发布任务，4-加入任务
     * @param remark 备注
     * @return 交易流水
     */
    PointsTransactionVO freezePoints(Long userId, Long taskId, BigDecimal amount, Integer freezeType, String remark);
    
    /**
     * 解冻积分（任务取消/退出时调用）
     * 
     * @param userId 用户ID
     * @param taskId 任务ID
     * @param amount 解冻金额（为null时解冻全部）
     * @param remark 备注
     * @return 交易流水
     */
    PointsTransactionVO unfreezePoints(Long userId, Long taskId, BigDecimal amount, String remark);
    
    /**
     * 任务结束后自动解冻（定时任务调用）
     */
    void autoUnfreezePoints();
    
    /**
     * 发送解冻前提醒（定时任务调用）
     */
    void sendUnfreezeRemind();
    
    /**
     * 查询用户积分账户
     */
    PointsAccountVO getPointsAccount(Long userId);
    
    /**
     * 查询用户积分流水
     */
    List<PointsTransactionVO> getPointsTransactions(Long userId, Integer pageNum, Integer pageSize);
    
    /**
     * 查询任务冻结记录
     */
    List<PointsTransactionVO> getTaskFreezeRecords(Long taskId);
    
    /**
     * 检查用户是否有足够积分
     */
    boolean hasEnoughPoints(Long userId, BigDecimal amount);
}