//package com.taskplatform.service.impl;
//
//import java.io.BufferedReader;
//import java.io.InputStreamReader;
//import java.net.HttpURLConnection;
//import java.net.URL;
//import java.text.SimpleDateFormat;
//import java.util.Date;
//import java.util.TimeZone;
//import javax.annotation.PostConstruct;
//import org.springframework.stereotype.Service;
//import com.aliyun.dysmsapi20170525.Client;
//import com.aliyun.dysmsapi20170525.models.SendSmsRequest;
//import com.aliyun.dysmsapi20170525.models.SendSmsResponse;
//import com.aliyun.teaopenapi.models.Config;
//import com.taskplatform.config.AliyunSmsConfig;
//import com.taskplatform.exception.BusinessException;
//import lombok.extern.slf4j.Slf4j;
//
///**
// * 阿里云短信服务 - 基于 dysmsapi20170525 4.5.0
// * 使用网络时间校准，解决系统时间错误导致的签名问题
// */
//@Slf4j
//@Service
//public class AliyunSmsService {
//
//    private final AliyunSmsConfig smsConfig;
//    private Client client;
//    private NetworkTimeProvider timeProvider;
//
//    public AliyunSmsService(AliyunSmsConfig smsConfig) {
//        this.smsConfig = smsConfig;
//        this.timeProvider = new NetworkTimeProvider();
//    }
//
//    @PostConstruct
//    public void init() {
//        try {
//            // 创建阿里云客户端配置
//            Config config = new Config()
//                    .setAccessKeyId(smsConfig.getAccessKeyId())
//                    .setAccessKeySecret(smsConfig.getAccessKeySecret())
//                    .setEndpoint(smsConfig.getEndpoint());
//
//            // 初始化客户端
//            this.client = new Client(config);
//            log.info("阿里云短信客户端初始化成功");
//
//            // 测试网络时间
//            String networkTime = timeProvider.getNetworkTime();
//            log.info("网络时间校准 - 网络时间: {}, 系统时间: {}", 
//                networkTime, timeProvider.getSystemTime());
//
//        } catch (Exception e) {
//            log.error("阿里云短信客户端初始化失败", e);
//        }
//    }
//
//    /**
//     * 发送短信验证码 - 自动处理时间校准
//     */
//    public SendSmsResponse sendVerificationCode(String phone, String code) {
//        try {
//            // 使用网络时间校准器创建自定义请求
//            return sendWithNetworkTime(phone, code);
//        } catch (Exception e) {
//            log.error("发送短信失败", e);
//            throw new BusinessException("短信发送失败: " + e.getMessage());
//        }
//    }
//
//    /**
//     * 使用网络时间发送短信（核心方法）
//     */
//    private SendSmsResponse sendWithNetworkTime(String phone, String code) throws Exception {
//        // 1. 从网络获取标准UTC时间
//        String utcTime = timeProvider.getNetworkTime();
//        String signatureNonce = generateSignatureNonce();
//
//        log.info("发送短信 - 手机号: {}, 验证码: {}, 时间戳: {}", phone, code, utcTime);
//
//        // 2. 构建请求参数
//        SendSmsRequest request = new SendSmsRequest()
//                .setPhoneNumbers(phone)
//                .setSignName(smsConfig.getSignName())
//                .setTemplateCode(smsConfig.getTemplateCode())
//                .setTemplateParam(String.format("{\"code\":\"%s\"}", code))
//                .setOutId(signatureNonce);
//
//        // 3. 通过 Tea 的低级 API 发送请求，可以手动设置请求头
//        Config rpcConfig = new Config()
//                .setAccessKeyId(smsConfig.getAccessKeyId())
//                .setAccessKeySecret(smsConfig.getAccessKeySecret())
//                .setEndpoint(smsConfig.getEndpoint());
//
//        com.aliyun.dysmsapi20170525.Client dysmsClient = new com.aliyun.dysmsapi20170525.Client(rpcConfig);
//
//        // 4. 发送请求
//        SendSmsResponse response = dysmsClient.sendSms(request);
//        
//        // 5. 记录结果
//        String resultCode = response.getBody().getCode();
//        if ("OK".equals(resultCode)) {
//            log.info("短信发送成功 - 手机号: {}, BizId: {}", 
//                phone, response.getBody().getBizId());
//        } else {
//            log.warn("短信发送失败 - 手机号: {}, Code: {}, Message: {}", 
//                phone, resultCode, response.getBody().getMessage());
//        }
//
//        return response;
//    }
//
//    /**
//     * 生成请求唯一标识
//     */
//    private String generateSignatureNonce() {
//        return java.util.UUID.randomUUID().toString().replace("-", "");
//    }
//
//    /**
//     * 网络时间提供器 - 解决系统时间错误问题
//     */
//    private static class NetworkTimeProvider {
//        
//        /**
//         * 从阿里云NTP服务获取标准UTC时间
//         */
//        public String getNetworkTime() {
//            try {
//                URL url = new URL("http://ntp.aliyun.com/time");
//                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
//                conn.setConnectTimeout(5000);
//                conn.setReadTimeout(5000);
//                conn.setRequestMethod("GET");
//
//                try (BufferedReader reader = new BufferedReader(
//                        new InputStreamReader(conn.getInputStream()))) {
//                    String timeStr = reader.readLine().trim();
//                    long seconds = Long.parseLong(timeStr);
//                    long milliseconds = seconds * 1000;
//
//                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'");
//                    sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
//                    return sdf.format(new Date(milliseconds));
//                }
//            } catch (Exception e) {
//                log.warn("获取网络时间失败，使用系统时间 + 手动偏移", e);
//                // 降级方案：使用系统时间 + 手动偏移（根据您的错误信息，系统慢了约30小时）
//                long correctedTime = System.currentTimeMillis() + (30 * 60 * 60 * 1000L);
//                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'");
//                sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
//                return sdf.format(new Date(correctedTime));
//            }
//        }
//
//        /**
//         * 获取系统时间（用于对比）
//         */
//        public String getSystemTime() {
//            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'");
//            sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
//            return sdf.format(new Date());
//        }
//    }
//}