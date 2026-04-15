-- OFD 文档转换系统数据库脚本
-- 适用环境：MySQL 8.0+
-- 字符集：utf8mb4

CREATE DATABASE IF NOT EXISTS `ofd_converter`
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_0900_ai_ci;

USE `ofd_converter`;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS `convert_record`;
DROP TABLE IF EXISTS `convert_task`;
DROP TABLE IF EXISTS `file_info`;
DROP TABLE IF EXISTS `sys_log`;
DROP TABLE IF EXISTS `sys_config`;
DROP TABLE IF EXISTS `user`;

CREATE TABLE `user` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名，系统唯一',
  `password` VARCHAR(255) NOT NULL COMMENT '密码，加密后存储',
  `nickname` VARCHAR(50) NOT NULL DEFAULT '' COMMENT '昵称',
  `real_name` VARCHAR(50) NOT NULL DEFAULT '' COMMENT '真实姓名',
  `email` VARCHAR(100) NOT NULL DEFAULT '' COMMENT '邮箱',
  `phone` VARCHAR(20) NOT NULL DEFAULT '' COMMENT '手机号',
  `avatar_url` VARCHAR(255) NOT NULL DEFAULT '' COMMENT '头像地址',
  `role_code` VARCHAR(20) NOT NULL DEFAULT 'USER' COMMENT '角色编码：USER-普通用户，ADMIN-管理员',
  `status` VARCHAR(20) NOT NULL DEFAULT 'ENABLED' COMMENT '用户状态：ENABLED-启用，DISABLED-禁用，LOCKED-锁定',
  `last_login_time` DATETIME NULL DEFAULT NULL COMMENT '最后登录时间',
  `last_login_ip` VARCHAR(64) NOT NULL DEFAULT '' COMMENT '最后登录IP',
  `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除标记：0-未删除，1-已删除',
  `remark` VARCHAR(500) NOT NULL DEFAULT '' COMMENT '备注',
  `created_by` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '创建人ID',
  `updated_by` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '更新人ID',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_username` (`username`),
  UNIQUE KEY `uk_user_email` (`email`),
  UNIQUE KEY `uk_user_phone` (`phone`),
  KEY `idx_user_role_status` (`role_code`, `status`),
  KEY `idx_user_created_time` (`created_time`),
  KEY `idx_user_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户表';

CREATE TABLE `file_info` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` BIGINT UNSIGNED NOT NULL COMMENT '上传用户ID',
  `original_file_name` VARCHAR(255) NOT NULL COMMENT '原始文件名',
  `stored_file_name` VARCHAR(255) NOT NULL COMMENT '服务器存储文件名',
  `file_ext` VARCHAR(20) NOT NULL DEFAULT '' COMMENT '文件扩展名，例如 ofd、pdf、docx',
  `mime_type` VARCHAR(100) NOT NULL DEFAULT '' COMMENT 'MIME类型',
  `file_size` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '文件大小，单位字节',
  `file_path` VARCHAR(500) NOT NULL COMMENT '文件存储路径',
  `file_hash` VARCHAR(64) NOT NULL DEFAULT '' COMMENT '文件哈希值，推荐SHA-256',
  `biz_type` VARCHAR(20) NOT NULL DEFAULT 'SOURCE' COMMENT '业务类型：SOURCE-源文件，RESULT-结果文件，TEMP-临时文件',
  `storage_type` VARCHAR(20) NOT NULL DEFAULT 'LOCAL' COMMENT '存储类型：LOCAL-本地存储',
  `file_status` VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' COMMENT '文件状态：ACTIVE-有效，EXPIRED-过期，DELETED-已删除',
  `check_status` VARCHAR(20) NOT NULL DEFAULT 'PASSED' COMMENT '校验状态：PASSED-通过，REJECTED-拒绝，PENDING-待校验',
  `expire_time` DATETIME NULL DEFAULT NULL COMMENT '过期时间，用于30天自动清理',
  `last_access_time` DATETIME NULL DEFAULT NULL COMMENT '最后访问时间',
  `deleted_time` DATETIME NULL DEFAULT NULL COMMENT '逻辑删除时间',
  `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除标记：0-未删除，1-已删除',
  `remark` VARCHAR(500) NOT NULL DEFAULT '' COMMENT '备注',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_file_user_id` (`user_id`),
  KEY `idx_file_biz_type` (`biz_type`),
  KEY `idx_file_status_expire` (`file_status`, `expire_time`),
  KEY `idx_file_hash` (`file_hash`),
  KEY `idx_file_created_time` (`created_time`),
  KEY `idx_file_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='文件信息表';

CREATE TABLE `convert_task` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `task_no` VARCHAR(64) NOT NULL COMMENT '任务编号，系统唯一',
  `user_id` BIGINT UNSIGNED NOT NULL COMMENT '提交任务的用户ID',
  `source_file_id` BIGINT UNSIGNED NOT NULL COMMENT '源文件ID，关联file_info.id',
  `result_file_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '结果文件ID，关联file_info.id',
  `source_format` VARCHAR(20) NOT NULL DEFAULT '' COMMENT '源文件格式',
  `target_format` VARCHAR(20) NOT NULL DEFAULT '' COMMENT '目标文件格式',
  `task_status` VARCHAR(20) NOT NULL DEFAULT 'WAITING' COMMENT '任务状态：WAITING、PROCESSING、SUCCESS、FAILED',
  `priority` INT NOT NULL DEFAULT 0 COMMENT '任务优先级，数值越大优先级越高',
  `retry_count` INT NOT NULL DEFAULT 0 COMMENT '重试次数',
  `fail_reason` VARCHAR(1000) NOT NULL DEFAULT '' COMMENT '失败原因',
  `submit_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
  `start_time` DATETIME NULL DEFAULT NULL COMMENT '开始处理时间',
  `finish_time` DATETIME NULL DEFAULT NULL COMMENT '完成时间',
  `duration_ms` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '处理耗时，单位毫秒',
  `cleanup_time` DATETIME NULL DEFAULT NULL COMMENT '清理时间，通常为完成后30天',
  `deleted_time` DATETIME NULL DEFAULT NULL COMMENT '逻辑删除时间',
  `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除标记：0-未删除，1-已删除',
  `remark` VARCHAR(500) NOT NULL DEFAULT '' COMMENT '备注',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_convert_task_task_no` (`task_no`),
  KEY `idx_convert_task_user_status` (`user_id`, `task_status`),
  KEY `idx_convert_task_source_file` (`source_file_id`),
  KEY `idx_convert_task_result_file` (`result_file_id`),
  KEY `idx_convert_task_submit_time` (`submit_time`),
  KEY `idx_convert_task_cleanup_time` (`cleanup_time`),
  KEY `idx_convert_task_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='转换任务表';

CREATE TABLE `convert_record` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `task_id` BIGINT UNSIGNED NOT NULL COMMENT '任务ID，关联convert_task.id',
  `task_no` VARCHAR(64) NOT NULL COMMENT '任务编号，冗余字段便于检索',
  `user_id` BIGINT UNSIGNED NOT NULL COMMENT '所属用户ID',
  `source_file_id` BIGINT UNSIGNED NOT NULL COMMENT '源文件ID',
  `result_file_id` BIGINT UNSIGNED NULL DEFAULT NULL COMMENT '结果文件ID',
  `source_format` VARCHAR(20) NOT NULL DEFAULT '' COMMENT '源文件格式',
  `target_format` VARCHAR(20) NOT NULL DEFAULT '' COMMENT '目标文件格式',
  `task_status` VARCHAR(20) NOT NULL DEFAULT 'WAITING' COMMENT '任务最终状态：WAITING、PROCESSING、SUCCESS、FAILED',
  `source_file_size` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '源文件大小，单位字节',
  `result_file_size` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '结果文件大小，单位字节',
  `duration_ms` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '转换耗时，单位毫秒',
  `success_flag` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否成功：0-否，1-是',
  `download_count` INT NOT NULL DEFAULT 0 COMMENT '下载次数',
  `last_download_time` DATETIME NULL DEFAULT NULL COMMENT '最后下载时间',
  `fail_reason` VARCHAR(1000) NOT NULL DEFAULT '' COMMENT '失败原因',
  `expire_time` DATETIME NULL DEFAULT NULL COMMENT '记录过期时间，用于清理历史记录',
  `deleted_time` DATETIME NULL DEFAULT NULL COMMENT '逻辑删除时间',
  `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除标记：0-未删除，1-已删除',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_convert_record_task_id` (`task_id`),
  UNIQUE KEY `uk_convert_record_task_no` (`task_no`),
  KEY `idx_convert_record_user_status` (`user_id`, `task_status`),
  KEY `idx_convert_record_source_file` (`source_file_id`),
  KEY `idx_convert_record_result_file` (`result_file_id`),
  KEY `idx_convert_record_success_flag` (`success_flag`),
  KEY `idx_convert_record_expire_time` (`expire_time`),
  KEY `idx_convert_record_created_time` (`created_time`),
  KEY `idx_convert_record_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='转换记录表';

CREATE TABLE `sys_log` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `trace_id` VARCHAR(64) NOT NULL DEFAULT '' COMMENT '链路追踪ID',
  `log_type` VARCHAR(20) NOT NULL DEFAULT 'OPERATION' COMMENT '日志类型：LOGIN、OPERATION、CONVERT、ERROR、SYSTEM',
  `biz_type` VARCHAR(50) NOT NULL DEFAULT '' COMMENT '业务类型：USER、FILE、TASK、CONFIG等',
  `module_name` VARCHAR(100) NOT NULL DEFAULT '' COMMENT '模块名称',
  `operation_desc` VARCHAR(255) NOT NULL DEFAULT '' COMMENT '操作描述',
  `user_id` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '操作人ID，匿名访问可为0',
  `username` VARCHAR(50) NOT NULL DEFAULT '' COMMENT '操作人用户名',
  `request_method` VARCHAR(20) NOT NULL DEFAULT '' COMMENT '请求方法',
  `request_uri` VARCHAR(255) NOT NULL DEFAULT '' COMMENT '请求URI',
  `request_ip` VARCHAR(64) NOT NULL DEFAULT '' COMMENT '请求IP',
  `request_params` TEXT NULL COMMENT '请求参数',
  `response_data` TEXT NULL COMMENT '响应结果摘要',
  `operation_status` VARCHAR(20) NOT NULL DEFAULT 'SUCCESS' COMMENT '操作状态：SUCCESS、FAILED',
  `execute_time_ms` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '执行耗时，单位毫秒',
  `error_message` VARCHAR(2000) NOT NULL DEFAULT '' COMMENT '错误信息',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_sys_log_trace_id` (`trace_id`),
  KEY `idx_sys_log_user_id` (`user_id`),
  KEY `idx_sys_log_log_type` (`log_type`),
  KEY `idx_sys_log_biz_type` (`biz_type`),
  KEY `idx_sys_log_status_time` (`operation_status`, `created_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='系统日志表';

CREATE TABLE `sys_config` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `config_key` VARCHAR(100) NOT NULL COMMENT '配置键，系统唯一',
  `config_name` VARCHAR(100) NOT NULL COMMENT '配置名称',
  `config_value` VARCHAR(2000) NOT NULL DEFAULT '' COMMENT '配置值',
  `value_type` VARCHAR(20) NOT NULL DEFAULT 'STRING' COMMENT '值类型：STRING、NUMBER、BOOLEAN、JSON',
  `config_group` VARCHAR(50) NOT NULL DEFAULT 'SYSTEM' COMMENT '配置分组：SYSTEM、FILE、CONVERT、SECURITY',
  `is_system` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否系统内置：0-否，1-是',
  `sort_order` INT NOT NULL DEFAULT 0 COMMENT '排序号',
  `status` VARCHAR(20) NOT NULL DEFAULT 'ENABLED' COMMENT '状态：ENABLED、DISABLED',
  `remark` VARCHAR(500) NOT NULL DEFAULT '' COMMENT '备注',
  `deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除标记：0-未删除，1-已删除',
  `created_by` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '创建人ID',
  `updated_by` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '更新人ID',
  `created_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_sys_config_key` (`config_key`),
  KEY `idx_sys_config_group_status` (`config_group`, `status`),
  KEY `idx_sys_config_deleted` (`deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='系统参数表';

ALTER TABLE `file_info`
  ADD CONSTRAINT `fk_file_info_user_id`
  FOREIGN KEY (`user_id`) REFERENCES `user` (`id`);

ALTER TABLE `convert_task`
  ADD CONSTRAINT `fk_convert_task_user_id`
  FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
  ADD CONSTRAINT `fk_convert_task_source_file_id`
  FOREIGN KEY (`source_file_id`) REFERENCES `file_info` (`id`),
  ADD CONSTRAINT `fk_convert_task_result_file_id`
  FOREIGN KEY (`result_file_id`) REFERENCES `file_info` (`id`);

ALTER TABLE `convert_record`
  ADD CONSTRAINT `fk_convert_record_task_id`
  FOREIGN KEY (`task_id`) REFERENCES `convert_task` (`id`),
  ADD CONSTRAINT `fk_convert_record_user_id`
  FOREIGN KEY (`user_id`) REFERENCES `user` (`id`),
  ADD CONSTRAINT `fk_convert_record_source_file_id`
  FOREIGN KEY (`source_file_id`) REFERENCES `file_info` (`id`),
  ADD CONSTRAINT `fk_convert_record_result_file_id`
  FOREIGN KEY (`result_file_id`) REFERENCES `file_info` (`id`);

SET FOREIGN_KEY_CHECKS = 1;

-- 建议初始化的系统参数
INSERT INTO `sys_config` (
  `config_key`, `config_name`, `config_value`, `value_type`, `config_group`, `is_system`, `sort_order`, `status`, `remark`
) VALUES
  ('file.allowed.types', '允许上传的文件类型', 'ofd,pdf,doc,docx,xls,xlsx,png,jpg,jpeg', 'STRING', 'FILE', 1, 1, 'ENABLED', '用于文件类型校验'),
  ('file.max.size.mb', '单文件最大大小MB', '50', 'NUMBER', 'FILE', 1, 2, 'ENABLED', '上传文件大小限制'),
  ('task.expire.days', '任务保留天数', '30', 'NUMBER', 'CONVERT', 1, 3, 'ENABLED', '转换任务和历史记录过期清理天数'),
  ('task.max.retry.count', '任务最大重试次数', '3', 'NUMBER', 'CONVERT', 1, 4, 'ENABLED', '失败任务最大重试次数'),
  ('security.jwt.expire.minutes', 'JWT过期时间分钟', '120', 'NUMBER', 'SECURITY', 1, 5, 'ENABLED', '登录令牌过期时间');
