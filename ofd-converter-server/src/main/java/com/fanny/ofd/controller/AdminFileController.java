package com.fanny.ofd.controller;

import com.fanny.ofd.common.result.Result;
import com.fanny.ofd.dto.admin.AdminFileQueryDTO;
import com.fanny.ofd.service.AdminFileService;
import com.fanny.ofd.vo.admin.AdminFileVO;
import com.fanny.ofd.vo.common.PageResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/files")
public class AdminFileController {

  private final AdminFileService adminFileService;

  public AdminFileController(AdminFileService adminFileService) {
    this.adminFileService = adminFileService;
  }

  @GetMapping
  public Result<PageResult<AdminFileVO>> page(@ModelAttribute AdminFileQueryDTO queryDTO) {
    return Result.success(adminFileService.page(queryDTO));
  }

  @DeleteMapping("/{id}")
  public Result<Void> delete(@PathVariable Long id) {
    adminFileService.delete(id);
    return Result.success("文件删除成功", null);
  }
}
