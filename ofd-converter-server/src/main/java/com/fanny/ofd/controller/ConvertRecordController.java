package com.fanny.ofd.controller;

import com.fanny.ofd.common.result.Result;
import com.fanny.ofd.dto.record.RecordQueryDTO;
import com.fanny.ofd.service.ConvertRecordService;
import com.fanny.ofd.vo.common.PageResult;
import com.fanny.ofd.vo.record.ConvertRecordVO;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/records")
public class ConvertRecordController {

  private final ConvertRecordService convertRecordService;

  public ConvertRecordController(ConvertRecordService convertRecordService) {
    this.convertRecordService = convertRecordService;
  }

  @GetMapping
  public Result<PageResult<ConvertRecordVO>> page(@ModelAttribute RecordQueryDTO queryDTO) {
    return Result.success(convertRecordService.page(queryDTO));
  }

  @GetMapping("/{id}")
  public Result<ConvertRecordVO> getById(@PathVariable Long id) {
    return Result.success(convertRecordService.getById(id));
  }

  @DeleteMapping("/{id}")
  public Result<Void> delete(@PathVariable Long id) {
    convertRecordService.delete(id);
    return Result.success("记录删除成功", null);
  }
}
