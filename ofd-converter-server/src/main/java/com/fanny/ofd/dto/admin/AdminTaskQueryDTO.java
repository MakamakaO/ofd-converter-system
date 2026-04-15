package com.fanny.ofd.dto.admin;

import lombok.Data;

@Data
public class AdminTaskQueryDTO {

  private Integer pageNum = 1;
  private Integer pageSize = 10;
  private String taskStatus;
  private String sourceFormat;
  private String targetFormat;
  private String username;
  private String taskNo;
}
