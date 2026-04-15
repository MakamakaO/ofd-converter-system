package com.fanny.ofd.controller;

import com.fanny.ofd.common.result.Result;
import com.fanny.ofd.dto.task.CreateTaskRequest;
import com.fanny.ofd.dto.task.TaskQueryDTO;
import com.fanny.ofd.service.ConvertTaskService;
import com.fanny.ofd.vo.task.ConvertTaskVO;
import com.fanny.ofd.vo.task.CreateTaskResultVO;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tasks")
public class ConvertTaskController {

  private final ConvertTaskService convertTaskService;

  public ConvertTaskController(ConvertTaskService convertTaskService) {
    this.convertTaskService = convertTaskService;
  }

  @PostMapping
  public Result<CreateTaskResultVO> create(@Valid @RequestBody CreateTaskRequest request) {
    return Result.success("任务创建成功", convertTaskService.createTask(request));
  }

  @GetMapping
  public Result<List<ConvertTaskVO>> list(@ModelAttribute TaskQueryDTO queryDTO) {
    return Result.success(convertTaskService.list(queryDTO));
  }

  @GetMapping("/{id}")
  public Result<ConvertTaskVO> getById(@PathVariable Long id) {
    return Result.success(convertTaskService.getById(id));
  }

  @DeleteMapping("/{id}")
  public Result<Void> delete(@PathVariable Long id) {
    convertTaskService.delete(id);
    return Result.success("任务删除成功", null);
  }
}
