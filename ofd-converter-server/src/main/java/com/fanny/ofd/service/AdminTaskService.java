package com.fanny.ofd.service;

import com.fanny.ofd.dto.admin.AdminTaskQueryDTO;
import com.fanny.ofd.vo.admin.AdminTaskVO;
import com.fanny.ofd.vo.common.PageResult;

public interface AdminTaskService {

  PageResult<AdminTaskVO> page(AdminTaskQueryDTO queryDTO);
}
