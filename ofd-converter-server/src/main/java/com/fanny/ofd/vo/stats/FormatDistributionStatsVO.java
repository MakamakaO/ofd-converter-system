package com.fanny.ofd.vo.stats;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FormatDistributionStatsVO {

  private List<String> labels;
  private List<Long> totalCounts;
  private List<Long> successCounts;
  private List<Long> failedCounts;
  private List<FormatDistributionItemVO> items;
}
