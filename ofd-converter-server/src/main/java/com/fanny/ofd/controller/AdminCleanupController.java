package com.fanny.ofd.controller;

import com.fanny.ofd.common.result.Result;
import com.fanny.ofd.dto.admin.CleanupExecutionLogQueryDTO;
import com.fanny.ofd.security.LoginUser;
import com.fanny.ofd.security.SecurityUserContext;
import com.fanny.ofd.service.CleanupExecutionLogService;
import com.fanny.ofd.task.ExpiredDataCleanupTask;
import com.fanny.ofd.vo.admin.CleanupExecutionLogVO;
import com.fanny.ofd.vo.common.PageResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/cleanup")
public class AdminCleanupController {

  private final ExpiredDataCleanupTask expiredDataCleanupTask;
  private final CleanupExecutionLogService cleanupExecutionLogService;

  public AdminCleanupController(
    ExpiredDataCleanupTask expiredDataCleanupTask,
    CleanupExecutionLogService cleanupExecutionLogService
  ) {
    this.expiredDataCleanupTask = expiredDataCleanupTask;
    this.cleanupExecutionLogService = cleanupExecutionLogService;
  }

  @PostMapping("/execute")
  public Result<CleanupExecutionLogVO> execute() {
    LoginUser loginUser = SecurityUserContext.getLoginUser();
    CleanupExecutionLogVO result = expiredDataCleanupTask.executeManualCleanup(
      loginUser.getUser().getId(),
      loginUser.getUser().getUsername()
    );
    return Result.success("手动清理执行完成", result);
  }

  @GetMapping("/logs")
  public Result<PageResult<CleanupExecutionLogVO>> page(@ModelAttribute CleanupExecutionLogQueryDTO queryDTO) {
    return Result.success(cleanupExecutionLogService.page(queryDTO));
  }
}
