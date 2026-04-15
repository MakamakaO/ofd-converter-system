package com.fanny.ofd.task;

import com.fanny.ofd.entity.ConvertRecord;
import com.fanny.ofd.entity.ConvertTask;
import com.fanny.ofd.entity.FileInfo;
import com.fanny.ofd.entity.SysLog;
import com.fanny.ofd.mapper.ConvertRecordMapper;
import com.fanny.ofd.mapper.ConvertTaskMapper;
import com.fanny.ofd.mapper.FileInfoMapper;
import com.fanny.ofd.mapper.UserMapper;
import com.fanny.ofd.service.SysConfigService;
import com.fanny.ofd.service.SysLogService;
import java.time.Duration;
import java.time.LocalDateTime;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class ConvertTaskAsyncProcessor {

  private final ConvertTaskMapper convertTaskMapper;
  private final ConvertRecordMapper convertRecordMapper;
  private final FileInfoMapper fileInfoMapper;
  private final UserMapper userMapper;
  private final DocumentConversionEngine documentConversionEngine;
  private final SysLogService sysLogService;
  private final SysConfigService sysConfigService;

  public ConvertTaskAsyncProcessor(
    ConvertTaskMapper convertTaskMapper,
    ConvertRecordMapper convertRecordMapper,
    FileInfoMapper fileInfoMapper,
    UserMapper userMapper,
    DocumentConversionEngine documentConversionEngine,
    SysLogService sysLogService,
    SysConfigService sysConfigService
  ) {
    this.convertTaskMapper = convertTaskMapper;
    this.convertRecordMapper = convertRecordMapper;
    this.fileInfoMapper = fileInfoMapper;
    this.userMapper = userMapper;
    this.documentConversionEngine = documentConversionEngine;
    this.sysLogService = sysLogService;
    this.sysConfigService = sysConfigService;
  }

  @Async("convertTaskExecutor")
  public void processTask(Long taskId) {
    ConvertTask task = convertTaskMapper.selectById(taskId);
    if (task == null || Integer.valueOf(1).equals(task.getDeleted())) {
      return;
    }

    LocalDateTime startTime = LocalDateTime.now();
    convertTaskMapper.updateToProcessing(taskId, startTime);

    try {
      FileInfo sourceFile = fileInfoMapper.selectById(task.getSourceFileId());
      if (sourceFile == null) {
        throw new IllegalStateException("源文件不存在");
      }

      ConversionResult conversionResult = documentConversionEngine.convert(sourceFile, task.getTargetFormat());

      FileInfo resultFile = new FileInfo();
      resultFile.setUserId(task.getUserId());
      resultFile.setOriginalFileName(conversionResult.getOriginalFileName());
      resultFile.setStoredFileName(conversionResult.getStoredFileName());
      resultFile.setFileExt(conversionResult.getFileExt());
      resultFile.setMimeType(conversionResult.getMimeType());
      resultFile.setFileSize(conversionResult.getFileSize());
      resultFile.setFilePath(conversionResult.getFilePath());
      resultFile.setFileStatus("ACTIVE");
      fileInfoMapper.insert(resultFile);

      LocalDateTime finishTime = LocalDateTime.now();
      convertTaskMapper.updateToSuccess(
        taskId,
        resultFile.getId(),
        conversionResult.getFilePath(),
        finishTime,
        Duration.between(startTime, finishTime).toMillis()
      );
      upsertRecord(task, sourceFile, resultFile, finishTime, "SUCCESS", "");
      notifyTaskResult(task, "SUCCESS", "任务转换成功，结果文件已生成");
    } catch (Exception e) {
      LocalDateTime finishTime = LocalDateTime.now();
      long durationMs = Duration.between(startTime, finishTime).toMillis();
      convertTaskMapper.updateToFailed(
        taskId,
        e.getMessage(),
        finishTime,
        durationMs
      );
      FileInfo sourceFile = fileInfoMapper.selectById(task.getSourceFileId());
      upsertRecord(task, sourceFile, null, finishTime, "FAILED", e.getMessage());
      recordTaskFailedLog(task, e.getMessage(), durationMs);
      notifyTaskResult(task, "FAILED", e.getMessage());
    }
  }

  private void upsertRecord(
    ConvertTask task,
    FileInfo sourceFile,
    FileInfo resultFile,
    LocalDateTime finishTime,
    String taskStatus,
    String failReason
  ) {
    ConvertRecord record = new ConvertRecord();
    record.setTaskId(task.getId());
    record.setTaskNo(task.getTaskNo());
    record.setUserId(task.getUserId());
    record.setSourceFileId(task.getSourceFileId());
    record.setResultFileId(resultFile == null ? null : resultFile.getId());
    record.setFileName(resolveFileName(sourceFile, task));
    record.setSourceFormat(task.getSourceFormat());
    record.setTargetFormat(task.getTargetFormat());
    record.setTaskStatus(taskStatus);
    record.setDownloadLink(resultFile == null ? "" : "/api/files/download/" + resultFile.getId());
    record.setSourceFileSize(sourceFile == null || sourceFile.getFileSize() == null ? 0L : sourceFile.getFileSize());
    record.setResultFileSize(resultFile == null || resultFile.getFileSize() == null ? 0L : resultFile.getFileSize());
    record.setFailReason(failReason == null ? "" : failReason);
    record.setConvertedTime(finishTime);
    record.setExpireTime(finishTime.plusDays(30));

    ConvertRecord existing = convertRecordMapper.selectByTaskId(task.getId());
    if (existing == null) {
      convertRecordMapper.insert(record);
      return;
    }
    convertRecordMapper.updateByTaskId(record);
  }

  private String resolveFileName(FileInfo sourceFile, ConvertTask task) {
    if (sourceFile != null && sourceFile.getOriginalFileName() != null && !sourceFile.getOriginalFileName().isBlank()) {
      return sourceFile.getOriginalFileName();
    }
    return task.getTaskNo();
  }

  private void recordTaskFailedLog(ConvertTask task, String message, long durationMs) {
    try {
      SysLog sysLog = new SysLog();
      sysLog.setUserId(task.getUserId());
      sysLog.setUsername(resolveTaskUsername(task.getUserId()));
      sysLog.setModule("TASK");
      sysLog.setOperation("TASK_FAILED");
      sysLog.setMethod("ASYNC");
      sysLog.setRequestUri("/api/tasks/" + task.getId());
      sysLog.setIp("127.0.0.1");
      sysLog.setStatus("FAILED");
      sysLog.setMessage(message == null ? "" : message);
      sysLog.setDurationMs(durationMs);
      sysLogService.record(sysLog);
    } catch (Exception ignored) {
      // 异步任务日志失败不影响任务状态
    }
  }

  private void notifyTaskResult(ConvertTask task, String resultStatus, String message) {
    try {
      String enabled = sysConfigService.getEnabledConfigValue("notify.task-result.enabled");
      if (enabled == null || !Boolean.parseBoolean(enabled)) {
        return;
      }

      SysLog sysLog = new SysLog();
      sysLog.setUserId(task.getUserId());
      sysLog.setUsername(resolveTaskUsername(task.getUserId()));
      sysLog.setModule("NOTIFY");
      sysLog.setOperation("TASK_NOTIFY");
      sysLog.setMethod("ASYNC");
      sysLog.setRequestUri("/api/tasks/" + task.getId() + "/notify");
      sysLog.setIp("127.0.0.1");
      sysLog.setStatus("SUCCESS");
      sysLog.setMessage("任务状态：" + resultStatus + "，通知内容：" + (message == null ? "" : message));
      sysLog.setDurationMs(0L);
      sysLogService.record(sysLog);
    } catch (Exception ignored) {
      // 通知日志失败不影响任务结果
    }
  }

  private String resolveTaskUsername(Long userId) {
    var user = userMapper.selectById(userId);
    return user == null ? "system" : user.getUsername();
  }
}
