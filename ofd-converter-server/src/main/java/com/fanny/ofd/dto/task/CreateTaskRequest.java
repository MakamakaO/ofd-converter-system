package com.fanny.ofd.dto.task;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateTaskRequest {

  @NotNull(message = "源文件ID不能为空")
  private Long sourceFileId;

  @NotBlank(message = "目标格式不能为空")
  private String targetFormat;
}
