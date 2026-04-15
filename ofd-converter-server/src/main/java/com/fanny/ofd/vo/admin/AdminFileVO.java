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
public class AdminFileVO {

  private Long id;
  private Long userId;
  private String username;
  private String originalFileName;
  private String storedFileName;
  private String fileExt;
  private Long fileSize;
  private String fileStatus;
  private String filePath;
  private LocalDateTime createdTime;
}
