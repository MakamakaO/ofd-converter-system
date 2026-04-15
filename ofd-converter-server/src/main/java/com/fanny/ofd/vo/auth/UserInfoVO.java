package com.fanny.ofd.vo.auth;

import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserInfoVO {

  private Long id;
  private String username;
  private String nickname;
  private String email;
  private String role;
  private String status;
  private LocalDateTime createTime;
  private LocalDateTime updateTime;
}
