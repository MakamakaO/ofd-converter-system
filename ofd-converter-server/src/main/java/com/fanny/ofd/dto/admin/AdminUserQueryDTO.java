package com.fanny.ofd.dto.admin;

import lombok.Data;

@Data
public class AdminUserQueryDTO {

  private Integer pageNum = 1;
  private Integer pageSize = 10;
  private String keyword;
  private String status;
  private String role;
}
