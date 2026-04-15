package com.fanny.ofd.controller;

import com.fanny.ofd.common.result.Result;
import com.fanny.ofd.dto.auth.LoginRequest;
import com.fanny.ofd.dto.auth.RegisterRequest;
import com.fanny.ofd.dto.auth.UpdatePasswordRequest;
import com.fanny.ofd.dto.auth.UpdateProfileRequest;
import com.fanny.ofd.service.UserService;
import com.fanny.ofd.vo.auth.LoginVO;
import com.fanny.ofd.vo.auth.UserInfoVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

  private final UserService userService;

  public AuthController(UserService userService) {
    this.userService = userService;
  }

  @PostMapping("/register")
  public Result<Void> register(@Valid @RequestBody RegisterRequest request) {
    userService.register(request);
    return Result.success("注册成功", null);
  }

  @PostMapping("/login")
  public Result<LoginVO> login(@Valid @RequestBody LoginRequest request) {
    return Result.success("登录成功", userService.login(request));
  }

  @GetMapping("/me")
  public Result<UserInfoVO> me() {
    return Result.success(userService.getCurrentUser());
  }

  @PutMapping("/profile")
  public Result<UserInfoVO> updateProfile(@Valid @RequestBody UpdateProfileRequest request) {
    return Result.success("个人信息修改成功", userService.updateProfile(request));
  }

  @PutMapping("/password")
  public Result<Void> updatePassword(@Valid @RequestBody UpdatePasswordRequest request) {
    userService.updatePassword(request);
    return Result.success("密码修改成功", null);
  }

  @PostMapping("/logout")
  public Result<Void> logout() {
    userService.logout();
    return Result.success("退出登录成功", null);
  }
}
