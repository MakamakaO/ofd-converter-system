package com.fanny.ofd.service;

import com.fanny.ofd.dto.admin.AdminUserQueryDTO;
import com.fanny.ofd.vo.admin.AdminUserVO;
import com.fanny.ofd.vo.common.PageResult;

public interface AdminUserService {

  PageResult<AdminUserVO> page(AdminUserQueryDTO queryDTO);

  void updateStatus(Long id, String status);

  void delete(Long id);
}
