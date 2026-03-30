-- 创建数据库
CREATE DATABASE IF NOT EXISTS task_platform DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE task_platform;

-- 用户表
CREATE TABLE sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码（加密）',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(50) COMMENT '邮箱',
    create_time DATETIME NOT NULL COMMENT '创建时间',
    update_time DATETIME NOT NULL COMMENT '更新时间'
) COMMENT '用户表';

-- 任务表
CREATE TABLE sys_task (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    task_name VARCHAR(100) NOT NULL COMMENT '任务名称',
    task_desc TEXT COMMENT '任务描述',
    price DECIMAL(10,2) NOT NULL COMMENT '任务价格',
    publish_user_id BIGINT NOT NULL COMMENT '发布人ID',
    join_user_id BIGINT COMMENT '加入人ID',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '0-未开始 1-进行中 2-已完成 3-已取消',
    create_time DATETIME NOT NULL COMMENT '创建时间',
    update_time DATETIME NOT NULL COMMENT '更新时间'
) COMMENT '任务表';

-- 支付订单表
CREATE TABLE sys_pay_order (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    out_trade_no VARCHAR(50) NOT NULL COMMENT '商户订单号',
    trade_no VARCHAR(50) COMMENT '支付平台订单号',
    task_id BIGINT NOT NULL COMMENT '关联任务ID',
    user_id BIGINT NOT NULL COMMENT '支付用户ID',
    amount DECIMAL(10,2) NOT NULL COMMENT '支付金额',
    pay_type TINYINT NOT NULL COMMENT '1-支付宝 2-微信',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '0-待支付 1-已支付 2-已取消',
    create_time DATETIME NOT NULL COMMENT '创建时间',
    pay_time DATETIME COMMENT '支付时间'
) COMMENT '支付订单表';

-- 意见反馈表
CREATE TABLE sys_feedback (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    content TEXT NOT NULL COMMENT '反馈内容',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '0-未处理 1-已处理',
    create_time DATETIME NOT NULL COMMENT '创建时间'
) COMMENT '意见反馈表';


``````````````````````````````````````````````````
CREATE TABLE `sys_user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `password` varchar(100) NOT NULL COMMENT '加密密码',
  `phone` varchar(20) UNIQUE COMMENT '手机号',
  `email` varchar(50) UNIQUE COMMENT '邮箱',
  `verify_code` varchar(10) COMMENT '验证码',
  `code_expire_time` datetime COMMENT '验证码过期时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

````````````````````````````````````````````````````````
-- 1. 调整用户表（删除验证码相关字段）
ALTER TABLE `sys_user` 
DROP COLUMN `verify_code`,
DROP COLUMN `code_expire_time`;

-- 2. 新建短信表（支持验证码+通知短信）
CREATE TABLE `sys_sms` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '短信ID',
  `phone` varchar(20) NOT NULL COMMENT '接收手机号',
  `email` varchar(50) DEFAULT NULL COMMENT '接收邮箱（预留）',
  `sms_type` tinyint NOT NULL COMMENT '短信类型：1-注册验证码 2-找回密码验证码 3-通用通知 4-其他',
  `content` varchar(200) NOT NULL COMMENT '短信内容',
  `verify_code` varchar(10) DEFAULT NULL COMMENT '验证码（仅验证码类型有值）',
  `send_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
  `expire_time` datetime DEFAULT NULL COMMENT '过期时间（仅验证码类型有值）',
  `status` tinyint DEFAULT 0 COMMENT '发送状态：0-待发送 1-发送成功 2-发送失败',
  `biz_id` varchar(50) DEFAULT NULL COMMENT '业务ID（如用户ID/订单ID，关联业务）',
  PRIMARY KEY (`id`),
  KEY `idx_phone_type` (`phone`, `sms_type`),
  KEY `idx_expire_time` (`expire_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='短信记录表';

````````````````````````````````````````````````````````````





-- 支付订单表
CREATE TABLE IF NOT EXISTS `payment_order` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `order_no` VARCHAR(32) NOT NULL COMMENT '订单编号',
    `biz_order_no` VARCHAR(32) NOT NULL COMMENT '业务订单号',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `amount` DECIMAL(10,2) NOT NULL COMMENT '支付金额',
    `payment_type` TINYINT NOT NULL COMMENT '支付方式：1-微信，2-支付宝，3-余额',
    `biz_type` TINYINT NOT NULL COMMENT '业务类型：1-任务支付，2-充值，3-提现，4-保证金',
    `status` TINYINT DEFAULT 0 COMMENT '状态：0-待支付，1-支付成功，2-支付失败，3-已取消，4-已退款',
    `transaction_id` VARCHAR(64) COMMENT '第三方交易号',
    `pay_time` DATETIME COMMENT '支付时间',
    `notify_time` DATETIME COMMENT '回调时间',
    `notify_data` TEXT COMMENT '回调数据',
    `expire_time` DATETIME COMMENT '过期时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付订单表';

-- 钱包流水表（如果需要）
CREATE TABLE IF NOT EXISTS `wallet_log` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `user_id` BIGINT NOT NULL,
    `amount` DECIMAL(10,2) NOT NULL COMMENT '变动金额',
    `balance` DECIMAL(10,2) NOT NULL COMMENT '变动后余额',
    `type` TINYINT NOT NULL COMMENT '类型：1-充值，2-提现，3-任务收入，4-任务支出，5-退款',
    `biz_id` VARCHAR(32) COMMENT '业务ID',
    `remark` VARCHAR(255) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    KEY `idx_user_id` (`user_id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='钱包流水表';