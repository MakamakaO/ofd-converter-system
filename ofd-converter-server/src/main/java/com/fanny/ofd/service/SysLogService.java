package com.fanny.ofd.service;

import com.fanny.ofd.dto.admin.SysLogQueryDTO;
import com.fanny.ofd.entity.SysLog;
import com.fanny.ofd.vo.admin.SysLogStatsVO;
import com.fanny.ofd.vo.admin.SysLogVO;
import com.fanny.ofd.vo.common.PageResult;

public interface SysLogService {

  void record(SysLog sysLog);

  PageResult<SysLogVO> page(SysLogQueryDTO queryDTO);

  SysLogStatsVO stats(SysLogQueryDTO queryDTO);
}
