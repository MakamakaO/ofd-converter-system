package com.fanny.ofd.entity;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class User {

  private Long id;
  private String username;
  private String password;
  private String nickname;
  private String email;
  private String role;
  private String status;
  private LocalDateTime createTime;
  private LocalDateTime updateTime;
}
