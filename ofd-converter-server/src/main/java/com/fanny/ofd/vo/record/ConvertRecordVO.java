package com.fanny.ofd.vo.record;

import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ConvertRecordVO {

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
}
