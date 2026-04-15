package com.fanny.ofd.dto.admin;

import lombok.Data;

@Data
public class SysLogQueryDTO {

  private Integer pageNum = 1;
  private Integer pageSize = 10;
  private String module;
  private String operation;
  private String status;
  private String username;
  private String startTime;
  private String endTime;
}
