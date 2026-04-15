INSERT INTO `user` (`username`, `password`, `nickname`, `email`, `role_code`, `status`, `deleted`)
VALUES (
  'admin',
  '$2a$10$g1of8b2RjkM6.2g8Dz/4Eu7nx0JmWQ6YdExgkt1PyfuzMdGII4XES',
  '系统管理员',
  'admin@ofd.com',
  'ADMIN',
  'ENABLED',
  0
);

INSERT INTO `sys_config` (`config_key`, `config_name`, `config_value`, `config_type`, `remark`, `enabled`)
VALUES
  ('file.max.size', '文件上传大小限制', '52428800', 'NUMBER', '单位字节', 1),
  ('file.allowed.types', '允许上传格式', 'ofd,pdf,txt,doc,docx,xls,xlsx,png,jpg,jpeg,zip', 'STRING', '逗号分隔', 1),
  ('file.storage.root-dir', '文件保存根目录', '/tmp/ofd-converter-storage', 'STRING', '测试环境存储根路径', 1),
  ('data.retention.days', '文件和记录保留天数', '30', 'NUMBER', '超过该天数可由定时任务清理', 1),
  ('upload.batch.enabled', '是否开启批量上传', 'true', 'BOOLEAN', 'true-开启，false-关闭', 1),
  ('notify.task-result.enabled', '是否开启任务结果通知', 'false', 'BOOLEAN', 'true-开启，false-关闭', 1),
  ('convert.thread.pool.size', '转换线程池大小', '4', 'NUMBER', '异步任务线程池大小', 1);
