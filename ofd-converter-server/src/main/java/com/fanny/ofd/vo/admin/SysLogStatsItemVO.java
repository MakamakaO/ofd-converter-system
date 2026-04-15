package com.fanny.ofd.vo.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SysLogStatsItemVO {

  private String operation;
  private Long totalCount;
  private Long successCount;
  private Long failedCount;
}
