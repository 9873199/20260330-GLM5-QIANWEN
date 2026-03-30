-- H2数据库初始化脚本

-- 用户表
CREATE TABLE IF NOT EXISTS "user" (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    phone VARCHAR(20) UNIQUE,
    password VARCHAR(100) NOT NULL,
    nickname VARCHAR(50),
    avatar VARCHAR(255),
    avatar_thumb VARCHAR(255),
    signature VARCHAR(255),
    gender INT,
    birthday DATE,
    real_name VARCHAR(50),
    id_card VARCHAR(18),
    email VARCHAR(50),
    balance DECIMAL(10,2) DEFAULT 0,
    frozen_amount DECIMAL(10,2) DEFAULT 0,
    points INT DEFAULT 0,
    level INT DEFAULT 1,
    user_type INT DEFAULT 1 COMMENT '用户类型：1-前台用户，2-后台管理用户',
    status INT DEFAULT 1,
    last_login_ip VARCHAR(50),
    last_login_time TIMESTAMP,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 任务表
CREATE TABLE IF NOT EXISTS task (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    task_no VARCHAR(32) UNIQUE,
    title VARCHAR(100) NOT NULL,
    description TEXT,
    task_type VARCHAR(50),
    publisher_id BIGINT NOT NULL,
    receiver_id BIGINT,
    max_participants INT DEFAULT 4,
    current_participants INT DEFAULT 0,
    status INT DEFAULT 0,
    reward_amount DECIMAL(10,2),
    start_time TIMESTAMP,
    end_time TIMESTAMP,
    longitude DOUBLE,
    latitude DOUBLE,
    province VARCHAR(50),
    city VARCHAR(50),
    district VARCHAR(50),
    shop_name VARCHAR(100),
    address VARCHAR(255),
    tel VARCHAR(20),
    photos TEXT,
    group_success_time TIMESTAMP,
    is_locked INT DEFAULT 0,
    lock_time TIMESTAMP,
    complete_time TIMESTAMP,
    view_count INT DEFAULT 0,
    apply_count INT DEFAULT 0,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 任务参与者表
CREATE TABLE IF NOT EXISTS task_participant (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    task_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    seat_position VARCHAR(20),
    seat_index INT,
    join_time TIMESTAMP,
    status INT DEFAULT 1,
    notify_status INT DEFAULT 0,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 任务申请表
CREATE TABLE IF NOT EXISTS task_apply (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    task_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    status INT DEFAULT 0,
    apply_time TIMESTAMP,
    handle_time TIMESTAMP,
    remark VARCHAR(255),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 任务聊天记录表
CREATE TABLE IF NOT EXISTS task_chat (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    task_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    content TEXT NOT NULL,
    type INT DEFAULT 1,
    is_read INT DEFAULT 0,
    read_time TIMESTAMP,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 积分账户表
CREATE TABLE IF NOT EXISTS points_account (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    balance DECIMAL(10,2) DEFAULT 0,
    frozen_balance DECIMAL(10,2) DEFAULT 0,
    total_recharge DECIMAL(10,2) DEFAULT 0,
    total_withdraw DECIMAL(10,2) DEFAULT 0,
    total_transfer_in DECIMAL(10,2) DEFAULT 0,
    total_transfer_out DECIMAL(10,2) DEFAULT 0,
    last_recharge_time TIMESTAMP,
    last_withdraw_time TIMESTAMP,
    status INT DEFAULT 1,
    version INT DEFAULT 0,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 积分交易流水表
CREATE TABLE IF NOT EXISTS points_transaction (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    transaction_no VARCHAR(32) UNIQUE NOT NULL,
    user_id BIGINT NOT NULL,
    target_user_id BIGINT,
    biz_type INT NOT NULL,
    biz_id VARCHAR(32),
    amount DECIMAL(10,2) NOT NULL,
    before_balance DECIMAL(10,2),
    after_balance DECIMAL(10,2),
    before_frozen DECIMAL(10,2),
    after_frozen DECIMAL(10,2),
    status INT DEFAULT 1,
    remark VARCHAR(255),
    version INT DEFAULT 0,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 任务积分冻结记录表
CREATE TABLE IF NOT EXISTS task_freeze_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    task_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    points DECIMAL(10,2) NOT NULL,
    status INT DEFAULT 0,
    transaction_id BIGINT,
    remind_sent INT DEFAULT 0,
    unfreeze_time TIMESTAMP,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 充值订单表
CREATE TABLE IF NOT EXISTS recharge_order (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_no VARCHAR(32) UNIQUE NOT NULL,
    user_id BIGINT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    points DECIMAL(10,2) NOT NULL,
    payment_type INT,
    payment_status INT DEFAULT 0,
    out_trade_no VARCHAR(64),
    notify_data TEXT,
    notify_time TIMESTAMP,
    expire_time TIMESTAMP,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 提现订单表
CREATE TABLE IF NOT EXISTS withdraw_order (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_no VARCHAR(32) UNIQUE NOT NULL,
    user_id BIGINT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    points DECIMAL(10,2) NOT NULL,
    withdraw_type INT,
    account VARCHAR(100),
    account_name VARCHAR(50),
    status INT DEFAULT 0,
    remark VARCHAR(255),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 系统参数表
CREATE TABLE IF NOT EXISTS sys_param (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    param_key VARCHAR(50) UNIQUE NOT NULL,
    param_name VARCHAR(100),
    param_value VARCHAR(500),
    param_type INT DEFAULT 1,
    data_type VARCHAR(20),
    description VARCHAR(255),
    is_encrypted INT DEFAULT 0,
    is_editable INT DEFAULT 1,
    sort INT DEFAULT 0,
    status INT DEFAULT 1,
    create_by VARCHAR(50),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_by VARCHAR(50),
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 系统消息表
CREATE TABLE IF NOT EXISTS system_message (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    title VARCHAR(100) NOT NULL,
    content TEXT NOT NULL,
    type VARCHAR(20),
    biz_id BIGINT,
    is_read INT DEFAULT 0,
    read_time TIMESTAMP,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 字典类型表
CREATE TABLE IF NOT EXISTS dict_type (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    dict_type VARCHAR(50) UNIQUE NOT NULL,
    dict_name VARCHAR(100) NOT NULL,
    status INT DEFAULT 1,
    remark VARCHAR(255),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 字典数据表
CREATE TABLE IF NOT EXISTS dict_data (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    dict_type VARCHAR(50) NOT NULL,
    dict_label VARCHAR(100) NOT NULL,
    dict_value VARCHAR(100) NOT NULL,
    sort INT DEFAULT 0,
    status INT DEFAULT 1,
    remark VARCHAR(255),
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted INT DEFAULT 0
);

-- 短信验证码表
CREATE TABLE IF NOT EXISTS sms_code (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    phone VARCHAR(20) NOT NULL,
    code VARCHAR(10) NOT NULL,
    type INT NOT NULL,
    expire_time TIMESTAMP NOT NULL,
    used INT DEFAULT 0,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 支付订单表
CREATE TABLE IF NOT EXISTS payment_order (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_no VARCHAR(32) UNIQUE NOT NULL,
    biz_order_no VARCHAR(32) NOT NULL,
    user_id BIGINT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    payment_type INT NOT NULL,
    biz_type INT NOT NULL,
    status INT DEFAULT 0,
    transaction_id VARCHAR(64),
    pay_time TIMESTAMP,
    notify_time TIMESTAMP,
    notify_data TEXT,
    expire_time TIMESTAMP,
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 插入默认系统参数
INSERT INTO sys_param (param_key, param_name, param_value, param_type, data_type, description, sort, status) VALUES
('jwt.expiration', 'JWT Token有效期', '2592000', 1, 'long', 'JWT Token有效期，单位秒，默认30天', 1, 1),
('chat.enabled', '聊天功能开关', 'true', 1, 'boolean', '控制聊天论坛功能的开启和关闭', 2, 1),
('task.default.maxParticipants', '默认最大参与人数', '4', 1, 'integer', '创建任务时默认的最大参与人数', 3, 1),
('points.freeze.days', '积分冻结天数', '7', 1, 'integer', '任务完成后积分冻结的天数', 4, 1);

-- 插入admin用户 (密码: 88888888)
INSERT INTO user (phone, password, nickname, status, create_time, update_time) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EO', '系统管理员', 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
