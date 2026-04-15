package com.fanny.ofd.service;

import com.fanny.ofd.vo.stats.FormatDistributionStatsVO;
import com.fanny.ofd.vo.stats.StatsOverviewVO;
import com.fanny.ofd.vo.stats.StatsTrendVO;

public interface StatsService {

  StatsOverviewVO getUserOverview();

  StatsTrendVO getUserTrend(Integer days);

  StatsOverviewVO getAdminOverview();

  FormatDistributionStatsVO getAdminFormatDistribution();

  StatsTrendVO getAdminTrend(Integer days);
}
