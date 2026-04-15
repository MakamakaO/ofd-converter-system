package com.fanny.ofd.service;

import com.fanny.ofd.dto.auth.LoginRequest;
import com.fanny.ofd.dto.auth.RegisterRequest;
import com.fanny.ofd.dto.auth.UpdatePasswordRequest;
import com.fanny.ofd.dto.auth.UpdateProfileRequest;
import com.fanny.ofd.vo.auth.LoginVO;
import com.fanny.ofd.vo.auth.UserInfoVO;

public interface UserService {

  void register(RegisterRequest request);

  LoginVO login(LoginRequest request);

  UserInfoVO getCurrentUser();

  UserInfoVO updateProfile(UpdateProfileRequest request);

  void updatePassword(UpdatePasswordRequest request);

  void logout();
}
