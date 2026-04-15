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
public class AdminUserVO {

  private Long id;
  private String username;
  private String nickname;
  private String email;
  private String role;
  private String status;
  private LocalDateTime createTime;
  private LocalDateTime updateTime;
}
