package com.fanny.ofd.entity;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class CleanupExecutionLog {

  private Long id;
  private String triggerType;
  private Long triggerUserId;
  private String triggerUsername;
  private Integer retentionDays;
  private LocalDateTime expireBefore;
  private Integer cleanedRecordCount;
  private Integer cleanedFileCount;
  private Integer failedFileCount;
  private String status;
  private String message;
  private LocalDateTime startTime;
  private LocalDateTime finishTime;
  private Long durationMs;
  private LocalDateTime createTime;
}
