//package com.taskplatform.service;
//
//import java.math.BigDecimal;
//import java.util.Map;
//import javax.servlet.http.HttpServletRequest;
//import com.taskplatform.dto.CreatePaymentRequest;
//import com.taskplatform.entity.PaymentOrder;
//import com.taskplatform.vo.PaymentVO;
//
//public interface PaymentService {
//
//  /**
//   * 创建支付订单
//   */
//  PaymentVO createPayment(Long userId, CreatePaymentRequest request) throws Exception;
//
//  /**
//   * 发起支付宝支付
//   */
//  String alipayPay(PaymentOrder order) throws Exception;
//
//  /**
//   * 发起微信支付
//   */
//  Map<String, String> wechatPay(PaymentOrder order, String openId, String userIp) throws Exception;
//
//  /**
//   * 支付宝支付回调处理
//   */
//  String handleAlipayNotify(HttpServletRequest request) throws Exception;
//
//  /**
//   * 微信支付回调处理
//   */
//  String handleWechatNotify(String body, String signature, String serial, String timestamp,
//      String nonce) throws Exception;
//
//  /**
//   * 查询支付状态
//   */
//  PaymentVO queryPaymentStatus(String orderNo) throws Exception;
//
//  /**
//   * 关闭订单
//   */
//  void closeOrder(String orderNo) throws Exception;
//
//  /**
//   * 申请退款
//   */
//  void refund(String orderNo, BigDecimal amount, String reason) throws Exception;
//}
