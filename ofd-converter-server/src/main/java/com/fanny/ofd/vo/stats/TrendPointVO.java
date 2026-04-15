package com.fanny.ofd.vo.stats;

import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrendPointVO {

  private LocalDate date;
  private Long totalCount;
  private Long successCount;
  private Long failedCount;
}
