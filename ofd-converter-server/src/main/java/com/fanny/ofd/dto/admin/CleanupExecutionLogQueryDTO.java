package com.fanny.ofd.dto.admin;

import lombok.Data;

@Data
public class CleanupExecutionLogQueryDTO {

  private Integer pageNum = 1;
  private Integer pageSize = 10;
  private String triggerType;
  private String status;
  private String startTime;
  private String endTime;
}
