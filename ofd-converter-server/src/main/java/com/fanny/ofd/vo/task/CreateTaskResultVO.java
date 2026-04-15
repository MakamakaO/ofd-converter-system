package com.fanny.ofd.vo.task;

import java.util.List;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CreateTaskResultVO {

  private Boolean batch;
  private Integer createdCount;
  private Integer skippedCount;
  private List<String> skippedFiles;
  private ConvertTaskVO task;
  private List<ConvertTaskVO> tasks;
}
