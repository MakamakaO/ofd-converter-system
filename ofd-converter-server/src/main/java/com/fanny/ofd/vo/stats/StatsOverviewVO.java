package com.fanny.ofd.vo.stats;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StatsOverviewVO {

  private Long totalCount;
  private Long successCount;
  private Long failedCount;
  private Double successRate;
  private Long totalSourceFileSize;
  private Long totalResultFileSize;
}
