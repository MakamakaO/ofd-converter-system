package com.fanny.ofd.common.handler;

import com.fanny.ofd.common.exception.BusinessException;
import com.fanny.ofd.common.result.Result;
import jakarta.validation.ConstraintViolationException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(BusinessException.class)
  public Result<Void> handleBusinessException(BusinessException e) {
    return Result.error(e.getCode(), e.getMessage());
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public Result<Void> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
    String message = e.getBindingResult().getFieldError() == null
      ? "请求参数校验失败"
      : e.getBindingResult().getFieldError().getDefaultMessage();
    return Result.error(400, message);
  }

  @ExceptionHandler(BindException.class)
  public Result<Void> handleBindException(BindException e) {
    String message = e.getBindingResult().getFieldError() == null
      ? "请求参数绑定失败"
      : e.getBindingResult().getFieldError().getDefaultMessage();
    return Result.error(400, message);
  }

  @ExceptionHandler(ConstraintViolationException.class)
  public Result<Void> handleConstraintViolationException(ConstraintViolationException e) {
    return Result.error(400, e.getMessage());
  }

  @ExceptionHandler(Exception.class)
  public Result<Void> handleException(Exception e) {
    return Result.error("系统异常：" + e.getMessage());
  }
}
