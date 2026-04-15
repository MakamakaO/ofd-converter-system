package com.fanny.ofd.task;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ConversionResult {

  private String originalFileName;
  private String storedFileName;
  private String fileExt;
  private String mimeType;
  private Long fileSize;
  private String filePath;
}
