package com.fanny.ofd.controller;

import com.fanny.ofd.common.result.Result;
import com.fanny.ofd.dto.admin.SysLogQueryDTO;
import com.fanny.ofd.service.SysLogService;
import com.fanny.ofd.vo.admin.SysLogStatsVO;
import com.fanny.ofd.vo.admin.SysLogVO;
import com.fanny.ofd.vo.common.PageResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/logs")
public class AdminLogController {

  private final SysLogService sysLogService;

  public AdminLogController(SysLogService sysLogService) {
    this.sysLogService = sysLogService;
  }

  @GetMapping
  public Result<PageResult<SysLogVO>> page(@ModelAttribute SysLogQueryDTO queryDTO) {
    return Result.success(sysLogService.page(queryDTO));
  }

  @GetMapping("/stats")
  public Result<SysLogStatsVO> stats(@ModelAttribute SysLogQueryDTO queryDTO) {
    return Result.success(sysLogService.stats(queryDTO));
  }
}
