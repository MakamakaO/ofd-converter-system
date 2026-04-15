package com.fanny.ofd.service;

import com.fanny.ofd.dto.admin.AdminFileQueryDTO;
import com.fanny.ofd.vo.admin.AdminFileVO;
import com.fanny.ofd.vo.common.PageResult;

public interface AdminFileService {

  PageResult<AdminFileVO> page(AdminFileQueryDTO queryDTO);

  void delete(Long id);
}
