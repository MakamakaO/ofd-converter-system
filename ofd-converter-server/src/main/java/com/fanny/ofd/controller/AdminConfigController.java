package com.fanny.ofd.controller;

import com.fanny.ofd.common.result.Result;
import com.fanny.ofd.dto.admin.SysConfigQueryDTO;
import com.fanny.ofd.dto.admin.UpdateSysConfigRequest;
import com.fanny.ofd.service.SysConfigService;
import com.fanny.ofd.vo.admin.SysConfigVO;
import com.fanny.ofd.vo.common.PageResult;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/configs")
public class AdminConfigController {

  private final SysConfigService sysConfigService;

  public AdminConfigController(SysConfigService sysConfigService) {
    this.sysConfigService = sysConfigService;
  }

  @GetMapping
  public Result<PageResult<SysConfigVO>> page(@ModelAttribute SysConfigQueryDTO queryDTO) {
    return Result.success(sysConfigService.page(queryDTO));
  }

  @PutMapping("/{id}")
  public Result<Void> update(@PathVariable Long id, @Valid @RequestBody UpdateSysConfigRequest request) {
    sysConfigService.update(id, request);
    return Result.success("系统配置更新成功", null);
  }
}
