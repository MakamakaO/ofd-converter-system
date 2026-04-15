package com.fanny.ofd.task;

import com.fanny.ofd.entity.CleanupExecutionLog;
import com.fanny.ofd.entity.ConvertRecord;
import com.fanny.ofd.entity.FileInfo;
import com.fanny.ofd.entity.SysLog;
import com.fanny.ofd.mapper.ConvertRecordMapper;
import com.fanny.ofd.mapper.FileInfoMapper;
import com.fanny.ofd.service.CleanupExecutionLogService;
import com.fanny.ofd.service.SysConfigService;
import com.fanny.ofd.service.SysLogService;
import com.fanny.ofd.vo.admin.CleanupExecutionLogVO;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class ExpiredDataCleanupTask {

  static final String RETENTION_DAYS_CONFIG_KEY = "data.retention.days";

  private final FileInfoMapper fileInfoMapper;
  private final ConvertRecordMapper convertRecordMapper;
  private final SysConfigService sysConfigService;
  private final SysLogService sysLogService;
  private final CleanupExecutionLogService cleanupExecutionLogService;
  private final int defaultRetentionDays;

  public ExpiredDataCleanupTask(
    FileInfoMapper fileInfoMapper,
    ConvertRecordMapper convertRecordMapper,
    SysConfigService sysConfigService,
    SysLogService sysLogService,
    CleanupExecutionLogService cleanupExecutionLogService,
    @Value("${ofd.cleanup.retention-days:30}") int defaultRetentionDays
  ) {
    this.fileInfoMapper = fileInfoMapper;
    this.convertRecordMapper = convertRecordMapper;
    this.sysConfigService = sysConfigService;
    this.sysLogService = sysLogService;
    this.cleanupExecutionLogService = cleanupExecutionLogService;
    this.defaultRetentionDays = defaultRetentionDays;
  }

  @Scheduled(cron = "${ofd.cleanup.cron:0 0 3 * * ?}")
  public void scheduledCleanup() {
    executeCleanup("SCHEDULED", 0L, "system");
  }

  public CleanupSummary cleanupExpiredData() {
    return executeCleanup("SCHEDULED", 0L, "system");
  }

  public CleanupExecutionLogVO executeManualCleanup(Long operatorId, String operatorUsername) {
    return executeCleanup("MANUAL", operatorId, operatorUsername).toVO();
  }

  private CleanupSummary executeCleanup(String triggerType, Long operatorId, String operatorUsername) {
    LocalDateTime startTime = LocalDateTime.now();
    int retentionDays = resolveRetentionDays(triggerType);
    LocalDateTime expireBefore = LocalDateTime.now().minusDays(retentionDays);
    int cleanedRecordCount = 0;
    int cleanedFileCount = 0;
    int failedFileCount = 0;
    String status = "SUCCESS";
    String message;

    try {
      cleanedRecordCount = cleanupExpiredRecords(expireBefore, triggerType);
      CleanupFileResult fileResult = cleanupExpiredFiles(expireBefore, triggerType);
      cleanedFileCount = fileResult.cleanedCount();
      failedFileCount = fileResult.failedCount();
      if (failedFileCount > 0) {
        status = "FAILED";
      }
      message = buildSummaryMessage(retentionDays, expireBefore, cleanedRecordCount, cleanedFileCount, failedFileCount);
      recordLog("CLEANUP", "CLEANUP_SUMMARY", status, message, triggerType);
    } catch (Exception e) {
      status = "FAILED";
      message = "过期清理执行失败：" + e.getMessage();
      recordLog("CLEANUP", "CLEANUP_EXECUTION_FAILED", status, message, triggerType);
    }

    LocalDateTime finishTime = LocalDateTime.now();
    CleanupSummary summary = new CleanupSummary(
      null,
      triggerType,
      operatorId,
      operatorUsername,
      retentionDays,
      expireBefore,
      cleanedRecordCount,
      cleanedFileCount,
      failedFileCount,
      status,
      message,
      startTime,
      finishTime,
      Duration.between(startTime, finishTime).toMillis()
    );
    saveExecutionLog(summary);
    return summary;
  }

  private void saveExecutionLog(CleanupSummary summary) {
    CleanupExecutionLog log = new CleanupExecutionLog();
    log.setTriggerType(summary.triggerType());
    log.setTriggerUserId(summary.triggerUserId());
    log.setTriggerUsername(summary.triggerUsername());
    log.setRetentionDays(summary.retentionDays());
    log.setExpireBefore(summary.expireBefore());
    log.setCleanedRecordCount(summary.cleanedRecordCount());
    log.setCleanedFileCount(summary.cleanedFileCount());
    log.setFailedFileCount(summary.failedFileCount());
    log.setStatus(summary.status());
    log.setMessage(summary.message());
    log.setStartTime(summary.startTime());
    log.setFinishTime(summary.finishTime());
    log.setDurationMs(summary.durationMs());
    cleanupExecutionLogService.save(log);
    summary.setExecutionLogId(log.getId());
  }

  private int cleanupExpiredRecords(LocalDateTime expireBefore, String triggerType) {
    List<ConvertRecord> expiredRecords = convertRecordMapper.selectExpiredRecords(expireBefore);
    int cleanedCount = 0;
    for (ConvertRecord record : expiredRecords) {
      if (convertRecordMapper.markDeletedById(record.getId()) > 0) {
        cleanedCount++;
      }
    }
    if (cleanedCount > 0) {
      recordLog("CLEANUP", "CLEANUP_RECORDS", "SUCCESS", "清理过期转换记录 " + cleanedCount + " 条", triggerType);
    }
    return cleanedCount;
  }

  private CleanupFileResult cleanupExpiredFiles(LocalDateTime expireBefore, String triggerType) {
    List<FileInfo> expiredFiles = fileInfoMapper.selectExpiredFiles(expireBefore);
    int cleanedCount = 0;
    int failedCount = 0;
    for (FileInfo fileInfo : expiredFiles) {
      try {
        deletePhysicalFile(fileInfo);
        if (fileInfoMapper.markDeletedById(fileInfo.getId()) > 0) {
          cleanedCount++;
        }
      } catch (Exception e) {
        failedCount++;
        recordLog(
          "CLEANUP",
          "CLEANUP_FILE_FAILED",
          "FAILED",
          "清理文件失败，fileId=" + fileInfo.getId() + "，原因：" + e.getMessage(),
          triggerType
        );
      }
    }
    if (cleanedCount > 0) {
      recordLog("CLEANUP", "CLEANUP_FILES", "SUCCESS", "清理过期文件 " + cleanedCount + " 个", triggerType);
    }
    return new CleanupFileResult(cleanedCount, failedCount);
  }

  private void deletePhysicalFile(FileInfo fileInfo) throws IOException {
    if (!StringUtils.hasText(fileInfo.getFilePath())) {
      return;
    }
    Path filePath = Paths.get(fileInfo.getFilePath());
    Files.deleteIfExists(filePath);
  }

  private int resolveRetentionDays(String triggerType) {
    String configValue = sysConfigService.getEnabledConfigValue(RETENTION_DAYS_CONFIG_KEY);
    if (!StringUtils.hasText(configValue)) {
      return normalizeRetentionDays(defaultRetentionDays);
    }
    try {
      return normalizeRetentionDays(Integer.parseInt(configValue.trim()));
    } catch (NumberFormatException e) {
      recordLog("CLEANUP", "CLEANUP_CONFIG_INVALID", "FAILED", "保留天数配置无效，已回退默认值：" + configValue, triggerType);
      return normalizeRetentionDays(defaultRetentionDays);
    }
  }

  private int normalizeRetentionDays(int retentionDays) {
    return retentionDays <= 0 ? 30 : retentionDays;
  }

  private String buildSummaryMessage(
    int retentionDays,
    LocalDateTime expireBefore,
    int cleanedRecordCount,
    int cleanedFileCount,
    int failedFileCount
  ) {
    return "过期清理完成，保留天数=" + retentionDays
      + "，截止时间=" + expireBefore
      + "，记录清理=" + cleanedRecordCount
      + "，文件清理=" + cleanedFileCount
      + "，文件失败=" + failedFileCount;
  }

  private void recordLog(String module, String operation, String status, String message, String triggerType) {
    try {
      SysLog sysLog = new SysLog();
      sysLog.setUserId(0L);
      sysLog.setUsername("system");
      sysLog.setModule(module);
      sysLog.setOperation(operation);
      sysLog.setMethod(triggerType);
      sysLog.setRequestUri("MANUAL".equalsIgnoreCase(triggerType) ? "/api/admin/cleanup/execute" : "/system/cleanup/expired");
      sysLog.setIp("127.0.0.1");
      sysLog.setStatus(status);
      sysLog.setMessage(message);
      sysLog.setDurationMs(0L);
      sysLogService.record(sysLog);
    } catch (Exception ignored) {
      // 清理日志失败不阻断主流程
    }
  }

  public static final class CleanupSummary {

    private Long executionLogId;
    private final String triggerType;
    private final Long triggerUserId;
    private final String triggerUsername;
    private final int retentionDays;
    private final LocalDateTime expireBefore;
    private final int cleanedRecordCount;
    private final int cleanedFileCount;
    private final int failedFileCount;
    private final String status;
    private final String message;
    private final LocalDateTime startTime;
    private final LocalDateTime finishTime;
    private final long durationMs;

    public CleanupSummary(
      Long executionLogId,
      String triggerType,
      Long triggerUserId,
      String triggerUsername,
      int retentionDays,
      LocalDateTime expireBefore,
      int cleanedRecordCount,
      int cleanedFileCount,
      int failedFileCount,
      String status,
      String message,
      LocalDateTime startTime,
      LocalDateTime finishTime,
      long durationMs
    ) {
      this.executionLogId = executionLogId;
      this.triggerType = triggerType;
      this.triggerUserId = triggerUserId;
      this.triggerUsername = triggerUsername;
      this.retentionDays = retentionDays;
      this.expireBefore = expireBefore;
      this.cleanedRecordCount = cleanedRecordCount;
      this.cleanedFileCount = cleanedFileCount;
      this.failedFileCount = failedFileCount;
      this.status = status;
      this.message = message;
      this.startTime = startTime;
      this.finishTime = finishTime;
      this.durationMs = durationMs;
    }

    public CleanupExecutionLogVO toVO() {
      return CleanupExecutionLogVO.builder()
        .id(executionLogId)
        .triggerType(triggerType)
        .triggerUserId(triggerUserId)
        .triggerUsername(triggerUsername)
        .retentionDays(retentionDays)
        .expireBefore(expireBefore)
        .cleanedRecordCount(cleanedRecordCount)
        .cleanedFileCount(cleanedFileCount)
        .failedFileCount(failedFileCount)
        .status(status)
        .message(message)
        .startTime(startTime)
        .finishTime(finishTime)
        .durationMs(durationMs)
        .createTime(finishTime)
        .build();
    }

    public void setExecutionLogId(Long executionLogId) {
      this.executionLogId = executionLogId;
    }

    public Long executionLogId() { return executionLogId; }
    public String triggerType() { return triggerType; }
    public Long triggerUserId() { return triggerUserId; }
    public String triggerUsername() { return triggerUsername; }
    public int retentionDays() { return retentionDays; }
    public LocalDateTime expireBefore() { return expireBefore; }
    public int cleanedRecordCount() { return cleanedRecordCount; }
    public int cleanedFileCount() { return cleanedFileCount; }
    public int failedFileCount() { return failedFileCount; }
    public String status() { return status; }
    public String message() { return message; }
    public LocalDateTime startTime() { return startTime; }
    public LocalDateTime finishTime() { return finishTime; }
    public long durationMs() { return durationMs; }
  }

  private record CleanupFileResult(int cleanedCount, int failedCount) {
  }
}
