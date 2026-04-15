-- 文档转换任务模块初始化 SQL
-- 适用于 MySQL 8.0+

CREATE TABLE IF NOT EXISTS `convert_task` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `task_no` VARCHAR(64) NOT NULL COMMENT '任务编号',
  `user_id` BIGINT UNSIGNED NOT NULL COMMENT '任务所属用户ID',
  `source_file_id` BIGINT UNSIGNED NOT NULL COMMENT '源文件ID',
  `result_file_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '结果文件ID',
  `source_format` VARCHAR(20) NOT NULL DEFAULT '' COMMENT '源文件格式',
  `target_format` VARCHAR(20) NOT NULL DEFAULT '' COMMENT '目标格式',
  `task_status` VARCHAR(20) NOT NULL DEFAULT 'WAITING' COMMENT '任务状态：WAITING、PROCESSING、SUCCESS、FAILED',
  `fail_reason` VARCHAR(1000) NOT NULL DEFAULT '' COMMENT '失败原因',
  `result_file_path` VARCHAR(500) NOT NULL DEFAULT '' COMMENT '结果文件路径',
  `submit_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
  `start_time` DATETIME NULL DEFAULT NULL COMMENT '开始处理时间',
  `finish_time` DATETIME NULL DEFAULT NULL COMMENT '处理完成时间',
  `duration_ms` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '处理耗时，毫秒',
  `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除标记：0-未删除，1-已删除',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_convert_task_task_no` (`task_no`),
  KEY `idx_convert_task_user_status` (`user_id`, `task_status`),
  KEY `idx_convert_task_source_file_id` (`source_file_id`),
  KEY `idx_convert_task_target_format` (`target_format`),
  KEY `idx_convert_task_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='转换任务表';
