package com.fanny.ofd.service.impl;

import com.fanny.ofd.common.exception.BusinessException;
import com.fanny.ofd.dto.auth.LoginRequest;
import com.fanny.ofd.dto.auth.RegisterRequest;
import com.fanny.ofd.dto.auth.UpdatePasswordRequest;
import com.fanny.ofd.dto.auth.UpdateProfileRequest;
import com.fanny.ofd.entity.User;
import com.fanny.ofd.mapper.UserMapper;
import com.fanny.ofd.security.JwtUtil;
import com.fanny.ofd.security.LoginUser;
import com.fanny.ofd.security.SecurityUserContext;
import com.fanny.ofd.service.UserService;
import com.fanny.ofd.vo.auth.LoginVO;
import com.fanny.ofd.vo.auth.UserInfoVO;
import java.util.HashMap;
import java.util.Map;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class UserServiceImpl implements UserService {

  private final UserMapper userMapper;
  private final PasswordEncoder passwordEncoder;
  private final AuthenticationManager authenticationManager;
  private final JwtUtil jwtUtil;

  public UserServiceImpl(
    UserMapper userMapper,
    PasswordEncoder passwordEncoder,
    AuthenticationManager authenticationManager,
    JwtUtil jwtUtil
  ) {
    this.userMapper = userMapper;
    this.passwordEncoder = passwordEncoder;
    this.authenticationManager = authenticationManager;
    this.jwtUtil = jwtUtil;
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void register(RegisterRequest request) {
    if (userMapper.selectByUsername(request.getUsername()) != null) {
      throw new BusinessException(400, "用户名已存在");
    }
    if (StringUtils.hasText(request.getEmail()) && userMapper.selectByEmail(request.getEmail()) != null) {
      throw new BusinessException(400, "邮箱已存在");
    }

    User user = new User();
    user.setUsername(request.getUsername());
    user.setPassword(passwordEncoder.encode(request.getPassword()));
    user.setNickname(request.getNickname());
    user.setEmail(request.getEmail());
    user.setRole("USER");
    user.setStatus("ENABLED");
    userMapper.insert(user);
  }

  @Override
  public LoginVO login(LoginRequest request) {
    try {
      LoginUser loginUser = (LoginUser) authenticationManager.authenticate(
        new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
      ).getPrincipal();

      Map<String, Object> claims = new HashMap<>();
      claims.put("userId", loginUser.getUser().getId());
      claims.put("role", loginUser.getUser().getRole());

      String token = jwtUtil.generateToken(loginUser.getUsername(), claims);
      return LoginVO.builder()
        .token(token)
        .tokenType("Bearer")
        .userInfo(buildUserInfo(loginUser.getUser()))
        .build();
    } catch (BadCredentialsException e) {
      throw new BusinessException(400, "用户名或密码错误");
    } catch (DisabledException e) {
      throw new BusinessException(403, "用户已被禁用");
    }
  }

  @Override
  public UserInfoVO getCurrentUser() {
    LoginUser loginUser = SecurityUserContext.getLoginUser();
    User latestUser = userMapper.selectById(loginUser.getUser().getId());
    if (latestUser == null) {
      throw new BusinessException(404, "用户不存在");
    }
    return buildUserInfo(latestUser);
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public UserInfoVO updateProfile(UpdateProfileRequest request) {
    LoginUser loginUser = SecurityUserContext.getLoginUser();
    User currentUser = userMapper.selectById(loginUser.getUser().getId());
    if (currentUser == null) {
      throw new BusinessException(404, "用户不存在");
    }

    User emailOwner = userMapper.selectByEmail(request.getEmail());
    if (emailOwner != null && !emailOwner.getId().equals(currentUser.getId())) {
      throw new BusinessException(400, "邮箱已存在");
    }

    userMapper.updateProfileById(currentUser.getId(), request.getNickname(), request.getEmail());
    User latestUser = userMapper.selectById(currentUser.getId());
    if (latestUser == null) {
      throw new BusinessException(404, "用户不存在");
    }
    return buildUserInfo(latestUser);
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void updatePassword(UpdatePasswordRequest request) {
    LoginUser loginUser = SecurityUserContext.getLoginUser();
    User user = userMapper.selectById(loginUser.getUser().getId());
    if (user == null) {
      throw new BusinessException(404, "用户不存在");
    }
    if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
      throw new BusinessException(400, "原密码不正确");
    }
    if (!request.getNewPassword().equals(request.getConfirmPassword())) {
      throw new BusinessException(400, "两次输入的新密码不一致");
    }
    if (request.getOldPassword().equals(request.getNewPassword())) {
      throw new BusinessException(400, "新密码不能与原密码相同");
    }
    userMapper.updatePasswordById(user.getId(), passwordEncoder.encode(request.getNewPassword()));
  }

  @Override
  public void logout() {
    // 前后端分离模式下通常由前端清除 token。
  }

  private UserInfoVO buildUserInfo(User user) {
    return UserInfoVO.builder()
      .id(user.getId())
      .username(user.getUsername())
      .nickname(user.getNickname())
      .email(user.getEmail())
      .role(user.getRole())
      .status(user.getStatus())
      .createTime(user.getCreateTime())
      .updateTime(user.getUpdateTime())
      .build();
  }
}
