package com.fanny.ofd.dto.admin;

import lombok.Data;

@Data
public class SysConfigQueryDTO {

  private Integer pageNum = 1;
  private Integer pageSize = 10;
  private String keyword;
}
