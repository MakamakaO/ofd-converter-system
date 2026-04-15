package com.fanny.ofd.entity;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class FileInfo {

  private Long id;
  private Long userId;
  private String originalFileName;
  private String storedFileName;
  private String fileExt;
  private String mimeType;
  private Long fileSize;
  private String filePath;
  private String fileStatus;
  private Integer deleted;
  private LocalDateTime createdTime;
  private LocalDateTime updatedTime;
}
