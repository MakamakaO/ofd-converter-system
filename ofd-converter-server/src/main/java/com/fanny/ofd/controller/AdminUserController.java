package com.fanny.ofd.controller;

import com.fanny.ofd.common.result.Result;
import com.fanny.ofd.dto.admin.AdminUserQueryDTO;
import com.fanny.ofd.dto.admin.UpdateUserStatusRequest;
import com.fanny.ofd.service.AdminUserService;
import com.fanny.ofd.vo.admin.AdminUserVO;
import com.fanny.ofd.vo.common.PageResult;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

  private final AdminUserService adminUserService;

  public AdminUserController(AdminUserService adminUserService) {
    this.adminUserService = adminUserService;
  }

  @GetMapping
  public Result<PageResult<AdminUserVO>> page(@ModelAttribute AdminUserQueryDTO queryDTO) {
    return Result.success(adminUserService.page(queryDTO));
  }

  @PutMapping("/{id}/status")
  public Result<Void> updateStatus(@PathVariable Long id, @Valid @RequestBody UpdateUserStatusRequest request) {
    adminUserService.updateStatus(id, request.getStatus());
    return Result.success("用户状态更新成功", null);
  }

  @DeleteMapping("/{id}")
  public Result<Void> delete(@PathVariable Long id) {
    adminUserService.delete(id);
    return Result.success("用户删除成功", null);
  }
}
