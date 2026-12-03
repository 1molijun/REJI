-- =============================================================
-- 注册登录教学示例 —— 在已有 mybatis 库中建表
--
-- 用法（二选一）：
--   1) 命令行：mysql -uroot -p < sql/auth_mybatis.sql
--   2) DataGrip / IDEA：打开本文件，全选执行
--
-- 说明：本脚本不创建新数据库，直接在已有的 mybatis 库中建表。
--       employee 和 user 两张表名与 mybatis 库里已有的
--       book / t_student / users 等不冲突，可共存。
-- =============================================================

USE mybatis;

-- -------------------------------------------------------------
-- 1. 管理端员工账号
-- -------------------------------------------------------------
CREATE TABLE IF NOT EXISTS employee (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    username    VARCHAR(32)  NOT NULL COMMENT '登录账号',
    password    VARCHAR(100) NOT NULL COMMENT '登录密码（BCrypt 哈希，不是明文）',
    name        VARCHAR(32)  NOT NULL COMMENT '姓名',
    phone       VARCHAR(20)           DEFAULT NULL COMMENT '手机号',
    role        VARCHAR(20)  NOT NULL DEFAULT 'EMPLOYEE' COMMENT '角色：ADMIN 超级管理员 / EMPLOYEE 普通员工',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1 启用 0 禁用',
    create_time DATETIME              DEFAULT NULL,
    update_time DATETIME              DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_employee_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '管理端员工账号';

-- -------------------------------------------------------------
-- 2. 用户端用户
--    注意表名 user 是 MySQL 关键字，SQL 里必须用反引号包裹。
--    mybatis 库里已有的 users（复数）是另一张表，互不影响。
-- -------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `user` (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    phone       VARCHAR(20)  NOT NULL COMMENT '手机号',
    name        VARCHAR(32)           DEFAULT NULL COMMENT '昵称',
    avatar      VARCHAR(255)          DEFAULT NULL COMMENT '头像',
    create_time DATETIME              DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_phone (phone)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT '用户表';

-- -------------------------------------------------------------
-- 3. 演示数据：两个管理端账号 + 一个停用账号，密码均为 123456
--    下面这串是 123456 的 BCrypt 哈希值。
-- -------------------------------------------------------------
INSERT INTO employee (username, password, name, phone, role, status, create_time, update_time)
SELECT 'admin', '$2a$10$sYWRqiynSNyM.w9EYZMxqOBMDKKLMe6hlm5r.rXtT8XOAyH5okdG.', '超级管理员', '13800000000', 'ADMIN', 1, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM employee WHERE username = 'admin');

INSERT INTO employee (username, password, name, phone, role, status, create_time, update_time)
SELECT 'manager', '$2a$10$sYWRqiynSNyM.w9EYZMxqOBMDKKLMe6hlm5r.rXtT8XOAyH5okdG.', '门店店长', '13800000001', 'EMPLOYEE', 1, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM employee WHERE username = 'manager');

INSERT INTO employee (username, password, name, phone, role, status, create_time, update_time)
SELECT 'disabled', '$2a$10$sYWRqiynSNyM.w9EYZMxqOBMDKKLMe6hlm5r.rXtT8XOAyH5okdG.', '已停用账号', '13800000009', 'EMPLOYEE', 0, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM employee WHERE username = 'disabled');

-- -------------------------------------------------------------
-- 4. 验证
-- -------------------------------------------------------------
-- SELECT username, role, status FROM employee;
-- SELECT * FROM `user`;