package com.taskplatform.controller;

import java.math.BigDecimal;
import java.util.List;

import javax.validation.Valid;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.taskplatform.common.api.ApiResult;
import com.taskplatform.dto.RechargeRequest;
import com.taskplatform.dto.TransferRequest;
import com.taskplatform.dto.WithdrawRequest;
import com.taskplatform.service.PointsService;
import com.taskplatform.util.JwtUtils;
import com.taskplatform.vo.PointsAccountVO;
import com.taskplatform.vo.PointsTransactionVO;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 积分控制器
 */
@Slf4j
@Api(tags = "积分管理")
@RestController
@RequestMapping("/points")
@RequiredArgsConstructor
public class PointsController {
    
    private final PointsService pointsService;
    private final JwtUtils jwtUtils;
    
    /**
     * 查询积分账户
     */
    @GetMapping("/account")
    @ApiOperation("查询积分账户")
    public ApiResult<PointsAccountVO> getPointsAccount(
            @RequestHeader("Authorization") String token) {
        Long userId = jwtUtils.getUserIdFromToken(jwtUtils.extractToken(token));
        PointsAccountVO account = pointsService.getPointsAccount(userId);
        return ApiResult.success(account);
    }
    
    /**
     * 查询积分流水
     */
    @GetMapping("/transactions")
    @ApiOperation("查询积分流水")
    public ApiResult<List<PointsTransactionVO>> getPointsTransactions(
            @RequestHeader("Authorization") String token,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        Long userId = jwtUtils.getUserIdFromToken(jwtUtils.extractToken(token));
        List<PointsTransactionVO> transactions = pointsService.getPointsTransactions(userId, pageNum, pageSize);
        return ApiResult.success(transactions);
    }
    
    /**
     * 查询任务冻结记录
     */
    @GetMapping("/task-freeze/{taskId}")
    @ApiOperation("查询任务冻结记录")
    public ApiResult<List<PointsTransactionVO>> getTaskFreezeRecords(
            @RequestHeader("Authorization") String token,
            @PathVariable Long taskId) {
        Long userId = jwtUtils.getUserIdFromToken(jwtUtils.extractToken(token));
        // 验证用户是否有权限查看该任务
        List<PointsTransactionVO> records = pointsService.getTaskFreezeRecords(taskId);
        return ApiResult.success(records);
    }
    
    /**
     * 创建充值订单
     */
    @PostMapping("/recharge")
    @ApiOperation("创建充值订单")
    public ApiResult<PointsTransactionVO> createRecharge(
            @RequestHeader("Authorization") String token,
            @Valid @RequestBody RechargeRequest request) {
        Long userId = jwtUtils.getUserIdFromToken(jwtUtils.extractToken(token));
        PointsTransactionVO result = pointsService.createRecharge(userId, request);
        return ApiResult.success("充值订单创建成功", result);
    }
    
    /**
     * 支付回调接口（微信/支付宝）
     * 注意：这个接口不需要token验证，由支付网关调用
     */
    @PostMapping("/payment/callback/{paymentType}")
    @ApiOperation("支付回调接口")
    public ApiResult<String> paymentCallback(
            @PathVariable String paymentType,
            @RequestParam String outTradeNo,
            @RequestBody String notifyData) {
        log.info("支付回调 - paymentType: {}, outTradeNo: {}", paymentType, outTradeNo);
        pointsService.handlePaymentCallback(outTradeNo, paymentType, notifyData);
        return ApiResult.success("回调处理成功");
    }
    
    /**
     * 创建提现订单
     */
    @PostMapping("/withdraw")
    @ApiOperation("创建提现订单")
    public ApiResult<PointsTransactionVO> createWithdraw(
            @RequestHeader("Authorization") String token,
            @Valid @RequestBody WithdrawRequest request) {
        Long userId = jwtUtils.getUserIdFromToken(jwtUtils.extractToken(token));
        PointsTransactionVO result = pointsService.createWithdraw(userId, request);
        return ApiResult.success("提现申请提交成功", result);
    }
    
    /**
     * 积分互转
     */
    @PostMapping("/transfer")
    @ApiOperation("积分互转")
    public ApiResult<PointsTransactionVO> transfer(
            @RequestHeader("Authorization") String token,
            @Valid @RequestBody TransferRequest request) {
        Long userId = jwtUtils.getUserIdFromToken(jwtUtils.extractToken(token));
        PointsTransactionVO result = pointsService.transfer(userId, request);
        return ApiResult.success("转账成功", result);
    }
    
    /**
     * 检查积分是否足够
     */
    @GetMapping("/check-balance")
    @ApiOperation("检查积分是否足够")
    public ApiResult<Boolean> checkBalance(
            @RequestHeader("Authorization") String token,
            @RequestParam BigDecimal amount) {
        Long userId = jwtUtils.getUserIdFromToken(jwtUtils.extractToken(token));
        boolean hasEnough = pointsService.hasEnoughPoints(userId, amount);
        return ApiResult.success(hasEnough);
    }
    
    /**
     * 管理员处理提现订单
     */
    @PostMapping("/admin/withdraw/process/{orderId}")
    @ApiOperation("管理员处理提现订单")
    public ApiResult<String> processWithdraw(
            @RequestHeader("Authorization") String token,
            @PathVariable Long orderId,
            @RequestParam Integer status,
            @RequestParam(required = false) String remark) {
        // TODO: 添加管理员权限验证
        Long userId = jwtUtils.getUserIdFromToken(jwtUtils.extractToken(token));
        pointsService.processWithdraw(orderId, status, remark);
        return ApiResult.success("处理成功");
    }
}