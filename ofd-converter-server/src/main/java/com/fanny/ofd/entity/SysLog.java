package com.fanny.ofd.entity;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class SysLog {

  private Long id;
  private Long userId;
  private String module;
  private String operation;
  private String method;
  private String requestUri;
  private String username;
  private String ip;
  private String status;
  private String message;
  private Long durationMs;
  private LocalDateTime createTime;
}
