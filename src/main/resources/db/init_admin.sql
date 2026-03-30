-- ========================================================
-- 初始化管理员用户脚本
-- 用户名: admin
-- 密码: 88888888 (BCrypt加密)
-- ========================================================

-- 插入管理员用户
-- 密码使用 BCrypt 加密，加密后的值为: $2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EO
-- 这是通过 BCryptPasswordEncoder 对 "88888888" 加密后的结果
INSERT INTO `user` (
    `phone`,
    `password`,
    `nickname`,
    `avatar`,
    `gender`,
    `user_type`,
    `status`,
    `balance`,
    `frozen_amount`,
    `points`,
    `level`,
    `create_time`,
    `update_time`,
    `deleted`
) VALUES (
    'admin',
    '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EO',
    '系统管理员',
    NULL,
    1,
    2,
    1,
    0.00,
    0.00,
    0,
    1,
    NOW(),
    NOW(),
    0
);

-- 注意: 如果用户已存在，可以使用以下更新语句
-- UPDATE `user` SET 
--     `password` = '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EO',
--     `update_time` = NOW()
-- WHERE `phone` = 'admin';
