package com.fanny.ofd.common.aspect;

import com.fanny.ofd.common.result.Result;
import com.fanny.ofd.dto.auth.LoginRequest;
import com.fanny.ofd.dto.auth.RegisterRequest;
import com.fanny.ofd.entity.SysLog;
import com.fanny.ofd.vo.auth.LoginVO;
import com.fanny.ofd.security.LoginUser;
import com.fanny.ofd.service.SysLogService;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Objects;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Aspect
@Component
public class SysLogAspect {

  private final SysLogService sysLogService;

  public SysLogAspect(SysLogService sysLogService) {
    this.sysLogService = sysLogService;
  }

  @Around("execution(public * com.fanny.ofd.controller..*(..))")
  public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
    RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
    if (!(attributes instanceof ServletRequestAttributes servletRequestAttributes)) {
      return joinPoint.proceed();
    }

    HttpServletRequest request = servletRequestAttributes.getRequest();
    if (request == null || "/error".equals(request.getRequestURI())) {
      return joinPoint.proceed();
    }

    long start = System.currentTimeMillis();
    String operationStatus = "SUCCESS";
    String errorMessage = "";

    try {
      Object result = joinPoint.proceed();
      if (result instanceof Result<?> resultBody && resultBody.getCode() != null && resultBody.getCode() >= 400) {
        operationStatus = "FAILED";
        errorMessage = resultBody.getMessage();
      }
      return result;
    } catch (Throwable throwable) {
      operationStatus = "FAILED";
      errorMessage = throwable.getMessage();
      throw throwable;
    } finally {
      try {
        sysLogService.record(buildLog(joinPoint, request, operationStatus, errorMessage, System.currentTimeMillis() - start));
      } catch (Exception ignored) {
        // 日志写入失败不影响主流程
      }
    }
  }

  private SysLog buildLog(
    ProceedingJoinPoint joinPoint,
    HttpServletRequest request,
    String operationStatus,
    String errorMessage,
    long durationMs
  ) {
    SysLog sysLog = new SysLog();
    sysLog.setModule(resolveModule(request.getRequestURI()));
    sysLog.setOperation(resolveOperation(request.getRequestURI(), request.getMethod()));
    sysLog.setMethod(request.getMethod());
    sysLog.setRequestUri(request.getRequestURI());
    sysLog.setStatus(operationStatus);
    sysLog.setMessage(errorMessage == null ? "" : errorMessage);
    sysLog.setDurationMs(durationMs);
    sysLog.setIp(resolveIpAddress(request));

    Object principal = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication() == null
      ? null
      : org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    if (principal instanceof LoginUser loginUser) {
      sysLog.setUserId(loginUser.getUser().getId());
      sysLog.setUsername(loginUser.getUsername());
    } else {
      sysLog.setUsername(resolveAnonymousUsername(joinPoint.getArgs()));
      sysLog.setUserId(resolveAnonymousUserId(joinPoint.getArgs()));
    }
    return sysLog;
  }

  private String resolveOperation(String requestUri, String method) {
    if ("POST".equalsIgnoreCase(method) && "/api/auth/register".equals(requestUri)) {
      return "REGISTER";
    }
    if ("POST".equalsIgnoreCase(method) && "/api/auth/login".equals(requestUri)) {
      return "LOGIN";
    }
    if ("POST".equalsIgnoreCase(method) && "/api/files/upload".equals(requestUri)) {
      return "FILE_UPLOAD";
    }
    if ("DELETE".equalsIgnoreCase(method) && requestUri.startsWith("/api/files/")) {
      return "FILE_DELETE";
    }
    if ("GET".equalsIgnoreCase(method) && requestUri.startsWith("/api/files/download/")) {
      return "FILE_DOWNLOAD";
    }
    if ("POST".equalsIgnoreCase(method) && "/api/tasks".equals(requestUri)) {
      return "TASK_CREATE";
    }
    if ("DELETE".equalsIgnoreCase(method) && requestUri.startsWith("/api/admin/users/")) {
      return "ADMIN_USER_DELETE";
    }
    if ("PUT".equalsIgnoreCase(method) && requestUri.contains("/status")) {
      return "ADMIN_USER_STATUS";
    }
    if ("DELETE".equalsIgnoreCase(method) && requestUri.startsWith("/api/admin/files/")) {
      return "ADMIN_FILE_DELETE";
    }
    if ("PUT".equalsIgnoreCase(method) && requestUri.startsWith("/api/admin/configs/")) {
      return "ADMIN_CONFIG_UPDATE";
    }
    if (requestUri.startsWith("/api/admin/")) {
      return "ADMIN_QUERY";
    }
    return "REQUEST";
  }

  private String resolveModule(String requestUri) {
    if (requestUri.startsWith("/api/auth")) {
      return "AUTH";
    }
    if (requestUri.startsWith("/api/files")) {
      return "FILE";
    }
    if (requestUri.startsWith("/api/tasks")) {
      return "TASK";
    }
    if (requestUri.startsWith("/api/records")) {
      return "RECORD";
    }
    if (requestUri.startsWith("/api/stats")) {
      return "STATS";
    }
    if (requestUri.startsWith("/api/admin/users")) {
      return "ADMIN_USER";
    }
    if (requestUri.startsWith("/api/admin/files")) {
      return "ADMIN_FILE";
    }
    if (requestUri.startsWith("/api/admin/tasks")) {
      return "ADMIN_TASK";
    }
    if (requestUri.startsWith("/api/admin/logs")) {
      return "ADMIN_LOG";
    }
    if (requestUri.startsWith("/api/admin/configs")) {
      return "ADMIN_CONFIG";
    }
    return "SYSTEM";
  }

  private String resolveIpAddress(HttpServletRequest request) {
    String xForwardedFor = request.getHeader("X-Forwarded-For");
    if (xForwardedFor != null && !xForwardedFor.isBlank()) {
      return xForwardedFor.split(",")[0].trim();
    }
    return Objects.toString(request.getRemoteAddr(), "");
  }

  private String resolveAnonymousUsername(Object[] args) {
    for (Object arg : args) {
      if (arg instanceof LoginRequest loginRequest) {
        return loginRequest.getUsername();
      }
      if (arg instanceof RegisterRequest registerRequest) {
        return registerRequest.getUsername();
      }
      if (arg instanceof Result<?> result && result.getData() instanceof LoginVO loginVO && loginVO.getUserInfo() != null) {
        return loginVO.getUserInfo().getUsername();
      }
    }
    return "anonymous";
  }

  private Long resolveAnonymousUserId(Object[] args) {
    for (Object arg : args) {
      if (arg instanceof Result<?> result && result.getData() instanceof LoginVO loginVO && loginVO.getUserInfo() != null) {
        return loginVO.getUserInfo().getId();
      }
    }
    return null;
  }
}
