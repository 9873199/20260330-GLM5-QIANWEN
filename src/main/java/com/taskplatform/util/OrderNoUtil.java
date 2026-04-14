package com.taskplatform.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import cn.hutool.core.util.IdUtil;

/**
 * 订单号生成工具类
 */
public final class OrderNoUtil {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private OrderNoUtil() {
        // 工具类禁止实例化
    }

    /**
     * 生成交易流水号
     *
     * @return 交易流水号
     */
    public static String generateTransactionNo() {
        return "P" + System.currentTimeMillis() + IdUtil.fastSimpleUUID().substring(0, 4);
    }

    /**
     * 生成订单号
     *
     * @param prefix 订单前缀
     * @return 订单号
     */
    public static String generateOrderNo(String prefix) {
        return prefix + LocalDateTime.now().format(DATE_FORMATTER) + IdUtil.fastSimpleUUID().substring(0, 4);
    }
}
