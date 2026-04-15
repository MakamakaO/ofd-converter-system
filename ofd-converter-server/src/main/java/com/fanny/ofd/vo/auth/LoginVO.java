package com.fanny.ofd.vo.auth;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LoginVO {

  private String token;
  private String tokenType;
  private UserInfoVO userInfo;
}
