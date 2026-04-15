-- 文件上传模块初始化 SQL
-- 适用于 MySQL 8.0+

CREATE TABLE IF NOT EXISTS `file_info` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT UNSIGNED NOT NULL COMMENT '上传用户ID',
  `original_file_name` VARCHAR(255) NOT NULL COMMENT '原始文件名',
  `stored_file_name` VARCHAR(255) NOT NULL COMMENT '存储文件名(UUID重命名)',
  `file_ext` VARCHAR(20) NOT NULL COMMENT '文件扩展名',
  `mime_type` VARCHAR(100) NOT NULL DEFAULT '' COMMENT 'MIME类型',
  `file_size` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '文件大小，单位字节',
  `file_path` VARCHAR(500) NOT NULL COMMENT '本地存储路径',
  `file_status` VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' COMMENT '文件状态：ACTIVE、DELETED',
  `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除标记：0-未删除，1-已删除',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_file_info_user_id` (`user_id`),
  KEY `idx_file_info_file_ext` (`file_ext`),
  KEY `idx_file_info_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='文件信息表';
