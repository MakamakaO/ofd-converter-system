package com.fanny.ofd.vo.admin;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminTaskVO {

  private Long id;
  private String taskNo;
  private Long userId;
  private String username;
  private Long sourceFileId;
  private Long resultFileId;
  private String sourceFileName;
  private String resultFileName;
  private String sourceFormat;
  private String targetFormat;
  private String taskStatus;
  private String failReason;
  private String resultFilePath;
  private LocalDateTime submitTime;
  private LocalDateTime startTime;
  private LocalDateTime finishTime;
  private Long durationMs;
}
