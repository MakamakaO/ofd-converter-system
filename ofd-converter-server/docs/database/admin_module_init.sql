CREATE TABLE IF NOT EXISTS `sys_log` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '用户ID',
  `module` VARCHAR(50) NOT NULL COMMENT '模块名称',
  `operation` VARCHAR(100) NOT NULL COMMENT '操作类型',
  `method` VARCHAR(20) NOT NULL COMMENT '请求方法',
  `request_uri` VARCHAR(255) NOT NULL COMMENT '请求路径',
  `username` VARCHAR(50) NOT NULL DEFAULT '' COMMENT '操作用户名',
  `ip` VARCHAR(64) NOT NULL DEFAULT '' COMMENT 'IP地址',
  `status` VARCHAR(20) NOT NULL COMMENT '操作状态：SUCCESS/FAILED',
  `message` VARCHAR(1000) NOT NULL DEFAULT '' COMMENT '日志消息',
  `duration_ms` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '耗时毫秒',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_sys_log_module_status` (`module`, `status`),
  KEY `idx_sys_log_username` (`username`),
  KEY `idx_sys_log_user_id` (`user_id`),
  KEY `idx_sys_log_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='系统日志表';

CREATE TABLE IF NOT EXISTS `sys_config` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `config_key` VARCHAR(100) NOT NULL COMMENT '配置键',
  `config_name` VARCHAR(100) NOT NULL COMMENT '配置名称',
  `config_value` VARCHAR(1000) NOT NULL COMMENT '配置值',
  `config_type` VARCHAR(30) NOT NULL DEFAULT 'STRING' COMMENT '配置类型',
  `remark` VARCHAR(500) NOT NULL DEFAULT '' COMMENT '备注',
  `enabled` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否启用：1-启用，0-禁用',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_sys_config_key` (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='系统参数配置表';

INSERT INTO `sys_config` (`config_key`, `config_name`, `config_value`, `config_type`, `remark`, `enabled`)
VALUES
  ('file.max.size', '文件上传大小限制', '52428800', 'NUMBER', '单位字节', 1),
  ('file.allowed.types', '允许上传格式', 'ofd,pdf,txt,doc,docx,xls,xlsx,png,jpg,jpeg,zip', 'STRING', '逗号分隔', 1),
  ('file.storage.root-dir', '文件保存根目录', '/data/ofd-converter/files', 'STRING', '本地文件存储根路径', 1),
  ('data.retention.days', '文件和记录保留天数', '30', 'NUMBER', '超过该天数可由定时任务清理', 1),
  ('upload.batch.enabled', '是否开启批量上传', 'true', 'BOOLEAN', 'true-开启，false-关闭', 1),
  ('notify.task-result.enabled', '是否开启任务结果通知', 'false', 'BOOLEAN', 'true-开启，false-关闭', 1),
  ('convert.thread.pool.size', '转换线程池大小', '4', 'NUMBER', '异步任务线程池大小', 1)
ON DUPLICATE KEY UPDATE
  `config_name` = VALUES(`config_name`),
  `config_value` = VALUES(`config_value`),
  `config_type` = VALUES(`config_type`),
  `remark` = VALUES(`remark`),
  `enabled` = VALUES(`enabled`);

CREATE TABLE IF NOT EXISTS `cleanup_execution_log` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `trigger_type` VARCHAR(20) NOT NULL COMMENT '触发方式：MANUAL/SCHEDULED',
  `trigger_user_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '触发用户ID',
  `trigger_username` VARCHAR(50) NOT NULL DEFAULT '' COMMENT '触发用户名',
  `retention_days` INT NOT NULL COMMENT '本次执行使用的保留天数',
  `expire_before` DATETIME NOT NULL COMMENT '清理截止时间',
  `cleaned_record_count` INT NOT NULL DEFAULT 0 COMMENT '清理记录数量',
  `cleaned_file_count` INT NOT NULL DEFAULT 0 COMMENT '清理文件数量',
  `failed_file_count` INT NOT NULL DEFAULT 0 COMMENT '文件删除失败数量',
  `status` VARCHAR(20) NOT NULL COMMENT '执行状态：SUCCESS/FAILED',
  `message` VARCHAR(1000) NOT NULL DEFAULT '' COMMENT '执行结果说明',
  `start_time` DATETIME NOT NULL COMMENT '开始时间',
  `finish_time` DATETIME NOT NULL COMMENT '结束时间',
  `duration_ms` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '执行耗时，毫秒',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_cleanup_execution_log_trigger_type` (`trigger_type`),
  KEY `idx_cleanup_execution_log_status` (`status`),
  KEY `idx_cleanup_execution_log_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='清理任务执行记录表';
