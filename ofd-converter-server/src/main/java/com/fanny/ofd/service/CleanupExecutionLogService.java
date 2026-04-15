package com.fanny.ofd.service;

import com.fanny.ofd.dto.admin.CleanupExecutionLogQueryDTO;
import com.fanny.ofd.entity.CleanupExecutionLog;
import com.fanny.ofd.vo.admin.CleanupExecutionLogVO;
import com.fanny.ofd.vo.common.PageResult;

public interface CleanupExecutionLogService {

  void save(CleanupExecutionLog cleanupExecutionLog);

  PageResult<CleanupExecutionLogVO> page(CleanupExecutionLogQueryDTO queryDTO);
}
