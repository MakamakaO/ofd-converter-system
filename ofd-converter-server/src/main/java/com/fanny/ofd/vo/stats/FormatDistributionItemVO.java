package com.fanny.ofd.vo.stats;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FormatDistributionItemVO {

  private String sourceFormat;
  private String targetFormat;
  private Long totalCount;
  private Long successCount;
  private Long failedCount;
}
