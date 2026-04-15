# OFD 文档转换系统数据库设计说明

## 1. 表关系说明

核心链路：

1. `user` 与 `file_info`：
   一个用户可以上传多个文件，因此是 `1:N` 关系。
2. `file_info` 与 `convert_task`：
   一个源文件可以创建多个转换任务，因此 `file_info.id -> convert_task.source_file_id` 是 `1:N`。
3. `convert_task` 与 `file_info`：
   一个转换任务处理完成后会生成一个结果文件，`convert_task.result_file_id` 指向结果文件。
4. `convert_task` 与 `convert_record`：
   当前设计为 `1:1`，任务表保存当前处理状态，记录表保存最终结果快照、下载次数和统计字段。
5. `user` 与 `convert_task`、`convert_record`：
   一个用户可以提交多个任务，也会拥有多条历史记录。
6. `sys_log`：
   通过 `user_id` 记录操作人，主要用于系统审计和排错，不强依赖业务主表。
7. `sys_config`：
   独立配置表，用于文件上传、任务过期、重试次数、JWT 过期时间等系统参数。

## 2. 各表设计要点

### 2.1 `user`

用途：

- 管理普通用户和管理员账号
- 存储注册、登录、状态控制、角色控制信息

关键字段：

- `role_code`：区分 `USER` 和 `ADMIN`
- `status`：控制账号是否可用
- `last_login_time`、`last_login_ip`：登录审计
- `deleted`：逻辑删除

### 2.2 `file_info`

用途：

- 管理上传的源文件和转换后的结果文件
- 支持文件类型校验、哈希去重、存储路径映射
- 支持过期清理

关键字段：

- `biz_type`：区分源文件、结果文件、临时文件
- `check_status`：支持上传后文件校验
- `expire_time`：30 天清理的关键字段
- `file_hash`：支持文件秒传、去重、完整性校验

### 2.3 `convert_task`

用途：

- 管理异步转换任务
- 追踪任务状态和执行生命周期

关键字段：

- `task_no`：对外任务编号
- `task_status`：必须支持 `WAITING`、`PROCESSING`、`SUCCESS`、`FAILED`
- `submit_time`、`start_time`、`finish_time`：支撑状态跟踪和性能统计
- `duration_ms`：便于统计耗时
- `cleanup_time`：任务自动清理时间

### 2.4 `convert_record`

用途：

- 记录任务完成后的历史结果
- 支持下载记录、历史展示、统计分析

关键字段：

- `success_flag`：便于统计成功率
- `source_file_size`、`result_file_size`：统计压缩效果、转换后大小变化
- `download_count`、`last_download_time`：支持下载分析
- `expire_time`：历史记录过期清理

### 2.5 `sys_log`

用途：

- 登录日志
- 操作日志
- 转换任务日志
- 异常日志

关键字段：

- `trace_id`：便于链路追踪
- `biz_type`、`module_name`：支持模块维度检索
- `operation_status`、`error_message`：定位错误

### 2.6 `sys_config`

用途：

- 配置允许上传文件类型
- 配置文件大小限制
- 配置任务保留天数
- 配置 JWT 有效期
- 配置任务重试次数

关键字段：

- `config_key`：唯一业务键
- `config_group`：按模块分组
- `value_type`：方便前后端做配置解析

## 3. 统计分析如何落表支持

为了支持“转换成功率、文件大小、转换数量”等需求，这次没有单独加统计表，而是先通过明细字段支撑查询统计：

1. 成功率：
   基于 `convert_record.success_flag` 和 `task_status`
2. 转换数量：
   基于 `convert_task.submit_time`、`convert_record.created_time` 按天/月聚合
3. 文件大小分析：
   基于 `convert_record.source_file_size`、`result_file_size`
4. 用户活跃分析：
   基于 `user.last_login_time`、`convert_task.user_id`
5. 文件类型分布：
   基于 `file_info.file_ext`、`convert_task.source_format`、`target_format`

如果后续数据量变大，再补充日报表、月报表、统计汇总表即可。

## 4. 30 天自动清理机制设计建议

建议以后端定时任务执行清理，SQL 和字段已经预留：

1. 文件清理：
   基于 `file_info.expire_time`、`file_info.file_status`
2. 任务清理：
   基于 `convert_task.cleanup_time`
3. 历史记录清理：
   基于 `convert_record.expire_time`

推荐逻辑：

1. 任务完成时，写入：
   - `convert_task.cleanup_time = DATE_ADD(finish_time, INTERVAL 30 DAY)`
   - `convert_record.expire_time = DATE_ADD(created_time, INTERVAL 30 DAY)`
   - `file_info.expire_time = DATE_ADD(created_time, INTERVAL 30 DAY)` 仅对结果文件生效
2. 定时任务每日扫描过期数据
3. 先删物理文件，再更新逻辑删除标记和删除时间

## 5. Java 实体类字段建议

以下字段命名适合 `Spring Boot + MyBatis`，并且与当前 SQL 的下划线命名可以通过驼峰映射直接对应。

### 5.1 `User`

```java
private Long id;
private String username;
private String password;
private String nickname;
private String realName;
private String email;
private String phone;
private String avatarUrl;
private String roleCode;
private String status;
private LocalDateTime lastLoginTime;
private String lastLoginIp;
private Integer deleted;
private String remark;
private Long createdBy;
private Long updatedBy;
private LocalDateTime createdTime;
private LocalDateTime updatedTime;
```

### 5.2 `FileInfo`

```java
private Long id;
private Long userId;
private String originalFileName;
private String storedFileName;
private String fileExt;
private String mimeType;
private Long fileSize;
private String filePath;
private String fileHash;
private String bizType;
private String storageType;
private String fileStatus;
private String checkStatus;
private LocalDateTime expireTime;
private LocalDateTime lastAccessTime;
private LocalDateTime deletedTime;
private Integer deleted;
private String remark;
private LocalDateTime createdTime;
private LocalDateTime updatedTime;
```

### 5.3 `ConvertTask`

```java
private Long id;
private String taskNo;
private Long userId;
private Long sourceFileId;
private Long resultFileId;
private String sourceFormat;
private String targetFormat;
private String taskStatus;
private Integer priority;
private Integer retryCount;
private String failReason;
private LocalDateTime submitTime;
private LocalDateTime startTime;
private LocalDateTime finishTime;
private Long durationMs;
private LocalDateTime cleanupTime;
private LocalDateTime deletedTime;
private Integer deleted;
private String remark;
private LocalDateTime createdTime;
private LocalDateTime updatedTime;
```

### 5.4 `ConvertRecord`

```java
private Long id;
private Long taskId;
private String taskNo;
private Long userId;
private Long sourceFileId;
private Long resultFileId;
private String sourceFormat;
private String targetFormat;
private String taskStatus;
private Long sourceFileSize;
private Long resultFileSize;
private Long durationMs;
private Integer successFlag;
private Integer downloadCount;
private LocalDateTime lastDownloadTime;
private String failReason;
private LocalDateTime expireTime;
private LocalDateTime deletedTime;
private Integer deleted;
private LocalDateTime createdTime;
private LocalDateTime updatedTime;
```

### 5.5 `SysLog`

```java
private Long id;
private String traceId;
private String logType;
private String bizType;
private String moduleName;
private String operationDesc;
private Long userId;
private String username;
private String requestMethod;
private String requestUri;
private String requestIp;
private String requestParams;
private String responseData;
private String operationStatus;
private Long executeTimeMs;
private String errorMessage;
private LocalDateTime createdTime;
```

### 5.6 `SysConfig`

```java
private Long id;
private String configKey;
private String configName;
private String configValue;
private String valueType;
private String configGroup;
private Integer isSystem;
private Integer sortOrder;
private String status;
private String remark;
private Integer deleted;
private Long createdBy;
private Long updatedBy;
private LocalDateTime createdTime;
private LocalDateTime updatedTime;
```

## 6. 第一阶段最少必须先建哪些表

MVP 第一阶段建议先建：

1. `user`
2. `file_info`
3. `convert_task`
4. `convert_record`

原因：

- 注册登录离不开 `user`
- 上传和下载离不开 `file_info`
- 异步转换离不开 `convert_task`
- 历史记录和统计最基础数据离不开 `convert_record`

## 7. 哪些表可以后续再补

第二阶段可以补：

1. `sys_log`
2. `sys_config`

原因：

- 这两张表是系统增强能力，不是 MVP 跑通的绝对前置条件
- 但如果你准备做毕业设计答辩展示，建议尽早补上，因为能明显提升系统完整度

## 8. 开发落地建议

1. 状态字段建议统一定义常量或枚举类，避免字符串硬编码。
2. MyBatis 开启 `mapUnderscoreToCamelCase=true`，当前设计可直接映射实体类。
3. 逻辑删除建议统一封装查询条件，避免把已删除数据查出来。
4. 如果后续引入 MyBatis-Plus，可直接复用这些字段设计。
