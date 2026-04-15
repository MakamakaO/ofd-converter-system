-- 转换记录模块初始化 SQL
-- 适用于 MySQL 8.0+

CREATE TABLE IF NOT EXISTS `convert_record` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `task_id` BIGINT UNSIGNED NOT NULL COMMENT '任务ID',
  `task_no` VARCHAR(64) NOT NULL COMMENT '任务编号',
  `user_id` BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
  `source_file_id` BIGINT UNSIGNED NOT NULL COMMENT '源文件ID',
  `result_file_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '结果文件ID',
  `file_name` VARCHAR(255) NOT NULL COMMENT '展示文件名称',
  `source_format` VARCHAR(20) NOT NULL COMMENT '原始格式',
  `target_format` VARCHAR(20) NOT NULL COMMENT '目标格式',
  `task_status` VARCHAR(20) NOT NULL COMMENT '转换状态',
  `download_link` VARCHAR(500) NOT NULL DEFAULT '' COMMENT '下载链接',
  `source_file_size` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '源文件大小',
  `result_file_size` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '结果文件大小',
  `fail_reason` VARCHAR(1000) NOT NULL DEFAULT '' COMMENT '失败原因',
  `converted_time` DATETIME NULL DEFAULT NULL COMMENT '转换时间',
  `expire_time` DATETIME NULL DEFAULT NULL COMMENT '过期时间，默认30天后清理',
  `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除标记：0-未删除，1-已删除',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_convert_record_task_id` (`task_id`),
  KEY `idx_convert_record_user_id` (`user_id`),
  KEY `idx_convert_record_status_time` (`task_status`, `converted_time`),
  KEY `idx_convert_record_source_target` (`source_format`, `target_format`),
  KEY `idx_convert_record_expire_time` (`expire_time`),
  KEY `idx_convert_record_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='转换记录表';
