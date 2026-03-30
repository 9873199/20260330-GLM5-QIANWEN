-- 初始化数据

-- 插入默认系统参数
INSERT INTO sys_param (param_key, param_name, param_value, param_type, data_type, description, sort, status) VALUES
('jwt.expiration', 'JWT Token有效期', '2592000', 1, 'long', 'JWT Token有效期，单位秒，默认30天', 1, 1),
('chat.enabled', '聊天功能开关', 'true', 1, 'boolean', '控制聊天论坛功能的开启和关闭', 2, 1),
('task.default.maxParticipants', '默认最大参与人数', '4', 1, 'integer', '创建任务时默认的最大参与人数', 3, 1),
('points.freeze.days', '积分冻结天数', '7', 1, 'integer', '任务完成后积分冻结的天数', 4, 1);

-- 插入admin用户 (密码: 88888888, 用户类型: 2-后台管理用户)
INSERT INTO "user" (phone, password, nickname, user_type, status, create_time, update_time) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EO', '系统管理员', 2, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
