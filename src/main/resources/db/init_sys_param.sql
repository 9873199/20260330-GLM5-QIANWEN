-- ========================================================
-- 初始化系统参数脚本
-- ========================================================

-- 聊天论坛功能开关
INSERT INTO `sys_param` (
    `param_key`,
    `param_name`,
    `param_value`,
    `param_type`,
    `data_type`,
    `description`,
    `is_encrypted`,
    `is_editable`,
    `sort`,
    `status`,
    `create_time`,
    `update_time`,
    `deleted`
) VALUES (
    'chat.enabled',
    '聊天论坛功能开关',
    'true',
    1,
    'boolean',
    '控制聊天论坛功能的开启和关闭，true-开启，false-关闭',
    0,
    1,
    1,
    1,
    NOW(),
    NOW(),
    0
) ON DUPLICATE KEY UPDATE
    `param_name` = VALUES(`param_name`),
    `description` = VALUES(`description`),
    `update_time` = NOW();

-- JWT Token有效期
INSERT INTO `sys_param` (
    `param_key`,
    `param_name`,
    `param_value`,
    `param_type`,
    `data_type`,
    `description`,
    `is_encrypted`,
    `is_editable`,
    `sort`,
    `status`,
    `create_time`,
    `update_time`,
    `deleted`
) VALUES (
    'jwt.expiration',
    'JWT Token有效期',
    '2592000',
    1,
    'long',
    'JWT Token有效期，单位秒，默认30天',
    0,
    1,
    2,
    1,
    NOW(),
    NOW(),
    0
) ON DUPLICATE KEY UPDATE
    `param_name` = VALUES(`param_name`),
    `description` = VALUES(`description`),
    `update_time` = NOW();

-- 任务默认最大参与人数
INSERT INTO `sys_param` (
    `param_key`,
    `param_name`,
    `param_value`,
    `param_type`,
    `data_type`,
    `description`,
    `is_encrypted`,
    `is_editable`,
    `sort`,
    `status`,
    `create_time`,
    `update_time`,
    `deleted`
) VALUES (
    'task.default.maxParticipants',
    '任务默认最大参与人数',
    '4',
    1,
    'integer',
    '创建任务时默认的最大参与人数',
    0,
    1,
    3,
    1,
    NOW(),
    NOW(),
    0
) ON DUPLICATE KEY UPDATE
    `param_name` = VALUES(`param_name`),
    `description` = VALUES(`description`),
    `update_time` = NOW();

-- 积分冻结天数
INSERT INTO `sys_param` (
    `param_key`,
    `param_name`,
    `param_value`,
    `param_type`,
    `data_type`,
    `description`,
    `is_encrypted`,
    `is_editable`,
    `sort`,
    `status`,
    `create_time`,
    `update_time`,
    `deleted`
) VALUES (
    'points.freeze.days',
    '积分冻结天数',
    '7',
    1,
    'integer',
    '任务完成后积分冻结的天数',
    0,
    1,
    4,
    1,
    NOW(),
    NOW(),
    0
) ON DUPLICATE KEY UPDATE
    `param_name` = VALUES(`param_name`),
    `description` = VALUES(`description`),
    `update_time` = NOW();
