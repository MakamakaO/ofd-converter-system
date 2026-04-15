package com.fanny.ofd.service;

import com.fanny.ofd.dto.task.CreateTaskRequest;
import com.fanny.ofd.dto.task.TaskQueryDTO;
import com.fanny.ofd.vo.task.ConvertTaskVO;
import com.fanny.ofd.vo.task.CreateTaskResultVO;
import java.util.List;

public interface ConvertTaskService {

  CreateTaskResultVO createTask(CreateTaskRequest request);

  List<ConvertTaskVO> list(TaskQueryDTO queryDTO);

  ConvertTaskVO getById(Long id);

  void delete(Long id);
}
