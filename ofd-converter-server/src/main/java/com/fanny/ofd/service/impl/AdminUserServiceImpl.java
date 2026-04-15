package com.fanny.ofd.service.impl;

import com.fanny.ofd.common.exception.BusinessException;
import com.fanny.ofd.dto.admin.AdminUserQueryDTO;
import com.fanny.ofd.entity.User;
import com.fanny.ofd.mapper.UserMapper;
import com.fanny.ofd.security.LoginUser;
import com.fanny.ofd.security.SecurityUserContext;
import com.fanny.ofd.service.AdminUserService;
import com.fanny.ofd.vo.admin.AdminUserVO;
import com.fanny.ofd.vo.common.PageResult;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class AdminUserServiceImpl implements AdminUserService {

  private final UserMapper userMapper;

  public AdminUserServiceImpl(UserMapper userMapper) {
    this.userMapper = userMapper;
  }

  @Override
  public PageResult<AdminUserVO> page(AdminUserQueryDTO queryDTO) {
    int pageNum = normalizePageNum(queryDTO.getPageNum());
    int pageSize = normalizePageSize(queryDTO.getPageSize());
    String keyword = trimToNull(queryDTO.getKeyword());
    String status = normalizeStatus(queryDTO.getStatus(), true);
    String role = normalizeRole(queryDTO.getRole());

    long total = userMapper.countByAdminCondition(keyword, status, role);
    List<AdminUserVO> list = userMapper.selectByAdminCondition(keyword, status, role, (pageNum - 1) * pageSize, pageSize);
    return new PageResult<>(total, pageNum, pageSize, list);
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void updateStatus(Long id, String status) {
    User user = requireUser(id);
    LoginUser currentUser = SecurityUserContext.getLoginUser();
    String normalizedStatus = normalizeStatus(status, false);
    if (currentUser.getUser().getId().equals(id) && "DISABLED".equals(normalizedStatus)) {
      throw new BusinessException(400, "不能禁用当前登录管理员");
    }
    if (userMapper.updateStatusById(id, normalizedStatus) <= 0) {
      throw new BusinessException(500, "更新用户状态失败");
    }
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void delete(Long id) {
    requireUser(id);
    LoginUser currentUser = SecurityUserContext.getLoginUser();
    if (currentUser.getUser().getId().equals(id)) {
      throw new BusinessException(400, "不能删除当前登录管理员");
    }
    if (userMapper.markDeletedById(id) <= 0) {
      throw new BusinessException(500, "删除用户失败");
    }
  }

  private User requireUser(Long id) {
    User user = userMapper.selectById(id);
    if (user == null) {
      throw new BusinessException(404, "用户不存在");
    }
    return user;
  }

  private int normalizePageNum(Integer pageNum) {
    return pageNum == null || pageNum < 1 ? 1 : pageNum;
  }

  private int normalizePageSize(Integer pageSize) {
    return pageSize == null || pageSize < 1 ? 10 : Math.min(pageSize, 100);
  }

  private String normalizeStatus(String status, boolean allowNull) {
    if (!StringUtils.hasText(status)) {
      return allowNull ? null : throwStatusError();
    }
    String normalized = status.trim().toUpperCase(Locale.ROOT);
    if (!List.of("ENABLED", "DISABLED").contains(normalized)) {
      throw new BusinessException(400, "用户状态不合法");
    }
    return normalized;
  }

  private String throwStatusError() {
    throw new BusinessException(400, "用户状态不能为空");
  }

  private String normalizeRole(String role) {
    if (!StringUtils.hasText(role)) {
      return null;
    }
    String normalized = role.trim().toUpperCase(Locale.ROOT);
    if (!List.of("USER", "ADMIN").contains(normalized)) {
      throw new BusinessException(400, "用户角色不合法");
    }
    return normalized;
  }

  private String trimToNull(String value) {
    return StringUtils.hasText(value) ? value.trim() : null;
  }
}
