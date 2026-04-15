package com.fanny.ofd.vo.task;

import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ConvertTaskVO {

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
  private String sourceFileName;
  private String resultFileName;
  private LocalDateTime submitTime;
  private LocalDateTime startTime;
  private LocalDateTime finishTime;
  private Long durationMs;
}
