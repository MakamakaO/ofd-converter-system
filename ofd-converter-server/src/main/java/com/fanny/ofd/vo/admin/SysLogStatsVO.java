package com.fanny.ofd.vo.admin;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SysLogStatsVO {

  private Long totalCount;
  private Long successCount;
  private Long failedCount;
  private List<SysLogStatsItemVO> items;
}
