package com.fanny.ofd.service;

import com.fanny.ofd.dto.admin.SysConfigQueryDTO;
import com.fanny.ofd.dto.admin.UpdateSysConfigRequest;
import com.fanny.ofd.vo.admin.SysConfigVO;
import com.fanny.ofd.vo.common.PageResult;

public interface SysConfigService {

  PageResult<SysConfigVO> page(SysConfigQueryDTO queryDTO);

  void update(Long id, UpdateSysConfigRequest request);

  String getEnabledConfigValue(String configKey);
}
