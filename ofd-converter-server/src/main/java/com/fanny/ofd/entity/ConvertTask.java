package com.fanny.ofd.entity;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class ConvertTask {

  private Long id;
  private String taskNo;
  private Long userId;
  private Long sourceFileId;
  private Long resultFileId;
  private String sourceFormat;
  private String targetFormat;
  private String taskStatus;
  private String failReason;
  private String resultFilePath;
  private LocalDateTime submitTime;
  private LocalDateTime startTime;
  private LocalDateTime finishTime;
  private Long durationMs;
  private Integer deleted;
  private LocalDateTime createdTime;
  private LocalDateTime updatedTime;
}
