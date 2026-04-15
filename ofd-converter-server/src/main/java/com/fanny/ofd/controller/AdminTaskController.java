package com.fanny.ofd.controller;

import com.fanny.ofd.common.result.Result;
import com.fanny.ofd.dto.admin.AdminTaskQueryDTO;
import com.fanny.ofd.service.AdminTaskService;
import com.fanny.ofd.vo.admin.AdminTaskVO;
import com.fanny.ofd.vo.common.PageResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/tasks")
public class AdminTaskController {

  private final AdminTaskService adminTaskService;

  public AdminTaskController(AdminTaskService adminTaskService) {
    this.adminTaskService = adminTaskService;
  }

  @GetMapping
  public Result<PageResult<AdminTaskVO>> page(@ModelAttribute AdminTaskQueryDTO queryDTO) {
    return Result.success(adminTaskService.page(queryDTO));
  }
}
