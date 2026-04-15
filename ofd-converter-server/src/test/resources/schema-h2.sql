DROP TABLE IF EXISTS `user`;

CREATE TABLE `user` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `username` VARCHAR(50) NOT NULL,
  `password` VARCHAR(255) NOT NULL,
  `nickname` VARCHAR(50) NOT NULL DEFAULT '',
  `email` VARCHAR(100) NOT NULL DEFAULT '',
  `role_code` VARCHAR(20) NOT NULL DEFAULT 'USER',
  `status` VARCHAR(20) NOT NULL DEFAULT 'ENABLED',
  `deleted` TINYINT NOT NULL DEFAULT 0,
  `created_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE UNIQUE INDEX `uk_user_username` ON `user` (`username`);
CREATE UNIQUE INDEX `uk_user_email` ON `user` (`email`);

DROP TABLE IF EXISTS `file_info`;

CREATE TABLE `file_info` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `user_id` BIGINT NOT NULL,
  `original_file_name` VARCHAR(255) NOT NULL,
  `stored_file_name` VARCHAR(255) NOT NULL,
  `file_ext` VARCHAR(20) NOT NULL,
  `mime_type` VARCHAR(100) NOT NULL DEFAULT '',
  `file_size` BIGINT NOT NULL DEFAULT 0,
  `file_path` VARCHAR(500) NOT NULL,
  `file_status` VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
  `deleted` TINYINT NOT NULL DEFAULT 0,
  `created_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX `idx_file_info_user_id` ON `file_info` (`user_id`);
CREATE INDEX `idx_file_info_file_ext` ON `file_info` (`file_ext`);

DROP TABLE IF EXISTS `convert_task`;

CREATE TABLE `convert_task` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `task_no` VARCHAR(64) NOT NULL,
  `user_id` BIGINT NOT NULL,
  `source_file_id` BIGINT NOT NULL,
  `result_file_id` BIGINT NULL,
  `source_format` VARCHAR(20) NOT NULL,
  `target_format` VARCHAR(20) NOT NULL,
  `task_status` VARCHAR(20) NOT NULL DEFAULT 'WAITING',
  `fail_reason` VARCHAR(1000) NOT NULL DEFAULT '',
  `result_file_path` VARCHAR(500) NOT NULL DEFAULT '',
  `submit_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `start_time` TIMESTAMP NULL,
  `finish_time` TIMESTAMP NULL,
  `duration_ms` BIGINT NOT NULL DEFAULT 0,
  `deleted` TINYINT NOT NULL DEFAULT 0,
  `created_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE UNIQUE INDEX `uk_convert_task_task_no` ON `convert_task` (`task_no`);
CREATE INDEX `idx_convert_task_user_status` ON `convert_task` (`user_id`, `task_status`);

DROP TABLE IF EXISTS `convert_record`;

CREATE TABLE `convert_record` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `task_id` BIGINT NOT NULL,
  `task_no` VARCHAR(64) NOT NULL,
  `user_id` BIGINT NOT NULL,
  `source_file_id` BIGINT NOT NULL,
  `result_file_id` BIGINT NULL,
  `file_name` VARCHAR(255) NOT NULL,
  `source_format` VARCHAR(20) NOT NULL,
  `target_format` VARCHAR(20) NOT NULL,
  `task_status` VARCHAR(20) NOT NULL,
  `download_link` VARCHAR(500) NOT NULL DEFAULT '',
  `source_file_size` BIGINT NOT NULL DEFAULT 0,
  `result_file_size` BIGINT NOT NULL DEFAULT 0,
  `fail_reason` VARCHAR(1000) NOT NULL DEFAULT '',
  `converted_time` TIMESTAMP NULL,
  `expire_time` TIMESTAMP NULL,
  `deleted` TINYINT NOT NULL DEFAULT 0,
  `created_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE UNIQUE INDEX `uk_convert_record_task_id` ON `convert_record` (`task_id`);
CREATE INDEX `idx_convert_record_user_id` ON `convert_record` (`user_id`);
CREATE INDEX `idx_convert_record_status_time` ON `convert_record` (`task_status`, `converted_time`);

DROP TABLE IF EXISTS `sys_log`;

CREATE TABLE `sys_log` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `user_id` BIGINT NULL,
  `module` VARCHAR(50) NOT NULL,
  `operation` VARCHAR(100) NOT NULL,
  `method` VARCHAR(20) NOT NULL,
  `request_uri` VARCHAR(255) NOT NULL,
  `username` VARCHAR(50) NOT NULL DEFAULT '',
  `ip` VARCHAR(64) NOT NULL DEFAULT '',
  `status` VARCHAR(20) NOT NULL,
  `message` VARCHAR(1000) NOT NULL DEFAULT '',
  `duration_ms` BIGINT NOT NULL DEFAULT 0,
  `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX `idx_sys_log_module_status` ON `sys_log` (`module`, `status`);
CREATE INDEX `idx_sys_log_username` ON `sys_log` (`username`);
CREATE INDEX `idx_sys_log_create_time` ON `sys_log` (`create_time`);
CREATE INDEX `idx_sys_log_user_id` ON `sys_log` (`user_id`);

DROP TABLE IF EXISTS `sys_config`;

CREATE TABLE `sys_config` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `config_key` VARCHAR(100) NOT NULL,
  `config_name` VARCHAR(100) NOT NULL,
  `config_value` VARCHAR(1000) NOT NULL,
  `config_type` VARCHAR(30) NOT NULL DEFAULT 'STRING',
  `remark` VARCHAR(500) NOT NULL DEFAULT '',
  `enabled` TINYINT NOT NULL DEFAULT 1,
  `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE UNIQUE INDEX `uk_sys_config_key` ON `sys_config` (`config_key`);

DROP TABLE IF EXISTS `cleanup_execution_log`;

CREATE TABLE `cleanup_execution_log` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `trigger_type` VARCHAR(20) NOT NULL,
  `trigger_user_id` BIGINT NULL,
  `trigger_username` VARCHAR(50) NOT NULL DEFAULT '',
  `retention_days` INT NOT NULL,
  `expire_before` TIMESTAMP NOT NULL,
  `cleaned_record_count` INT NOT NULL DEFAULT 0,
  `cleaned_file_count` INT NOT NULL DEFAULT 0,
  `failed_file_count` INT NOT NULL DEFAULT 0,
  `status` VARCHAR(20) NOT NULL,
  `message` VARCHAR(1000) NOT NULL DEFAULT '',
  `start_time` TIMESTAMP NOT NULL,
  `finish_time` TIMESTAMP NOT NULL,
  `duration_ms` BIGINT NOT NULL DEFAULT 0,
  `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX `idx_cleanup_execution_log_trigger_type` ON `cleanup_execution_log` (`trigger_type`);
CREATE INDEX `idx_cleanup_execution_log_status` ON `cleanup_execution_log` (`status`);
CREATE INDEX `idx_cleanup_execution_log_create_time` ON `cleanup_execution_log` (`create_time`);
