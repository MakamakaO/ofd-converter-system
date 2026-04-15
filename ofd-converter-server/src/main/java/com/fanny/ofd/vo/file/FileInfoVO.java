package com.fanny.ofd.vo.file;

import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class FileInfoVO {

  private Long id;
  private Long userId;
  private String originalFileName;
  private String storedFileName;
  private String fileExt;
  private String mimeType;
  private Long fileSize;
  private String filePath;
  private String fileStatus;
  private LocalDateTime createdTime;
}
