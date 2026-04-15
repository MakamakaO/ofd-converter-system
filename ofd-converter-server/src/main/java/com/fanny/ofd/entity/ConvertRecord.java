package com.fanny.ofd.entity;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class ConvertRecord {

  private Long id;
  private Long taskId;
  private String taskNo;
  private Long userId;
  private Long sourceFileId;
  private Long resultFileId;
  private String fileName;
  private String sourceFormat;
  private String targetFormat;
  private String taskStatus;
  private String downloadLink;
  private Long sourceFileSize;
  private Long resultFileSize;
  private String failReason;
  private LocalDateTime convertedTime;
  private LocalDateTime expireTime;
  private Integer deleted;
  private LocalDateTime createdTime;
  private LocalDateTime updatedTime;
}
