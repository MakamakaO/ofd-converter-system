package com.fanny.ofd.security;

import com.fanny.ofd.common.exception.BusinessException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUserContext {

  private SecurityUserContext() {
  }

  public static LoginUser getLoginUser() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    if (authentication == null || !(authentication.getPrincipal() instanceof LoginUser loginUser)) {
      throw new BusinessException(401, "未登录或登录已失效");
    }
    return loginUser;
  }
}
