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
public class SysLogVO {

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
