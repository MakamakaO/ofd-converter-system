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
public class StatsTrendVO {

  private Integer days;
  private List<String> dates;
  private List<Long> totalCounts;
  private List<Long> successCounts;
  private List<Long> failedCounts;
  private List<TrendPointVO> points;
}
