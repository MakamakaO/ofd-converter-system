-- 用户管理模块初始化 SQL
-- 适用于 MySQL 8.0+

CREATE TABLE IF NOT EXISTS `user` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名，唯一',
  `password` VARCHAR(255) NOT NULL COMMENT 'BCrypt 加密后的密码',
  `nickname` VARCHAR(50) NOT NULL DEFAULT '' COMMENT '昵称',
  `email` VARCHAR(100) NOT NULL DEFAULT '' COMMENT '邮箱',
  `role_code` VARCHAR(20) NOT NULL DEFAULT 'USER' COMMENT '角色：USER-普通用户，ADMIN-管理员',
  `status` VARCHAR(20) NOT NULL DEFAULT 'ENABLED' COMMENT '状态：ENABLED-启用，DISABLED-禁用',
  `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除标记：0-未删除，1-已删除',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_username` (`username`),
  UNIQUE KEY `uk_user_email` (`email`),
  KEY `idx_user_role_status` (`role_code`, `status`),
  KEY `idx_user_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户表';

-- 默认管理员账号：admin / 123456
INSERT INTO `user` (`username`, `password`, `nickname`, `email`, `role_code`, `status`)
VALUES (
  'admin',
  '$2a$10$g1of8b2RjkM6.2g8Dz/4Eu7nx0JmWQ6YdExgkt1PyfuzMdGII4XES',
  '系统管理员',
  'admin@ofd.com',
  'ADMIN',
  'ENABLED'
)
ON DUPLICATE KEY UPDATE
  `nickname` = VALUES(`nickname`),
  `role_code` = VALUES(`role_code`),
  `status` = VALUES(`status`);
