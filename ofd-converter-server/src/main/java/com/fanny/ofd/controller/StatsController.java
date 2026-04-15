package com.fanny.ofd.controller;

import com.fanny.ofd.common.result.Result;
import com.fanny.ofd.service.StatsService;
import com.fanny.ofd.vo.stats.FormatDistributionStatsVO;
import com.fanny.ofd.vo.stats.StatsOverviewVO;
import com.fanny.ofd.vo.stats.StatsTrendVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping
public class StatsController {

  private final StatsService statsService;

  public StatsController(StatsService statsService) {
    this.statsService = statsService;
  }

  @GetMapping("/api/stats/user/overview")
  public Result<StatsOverviewVO> getUserOverview() {
    return Result.success(statsService.getUserOverview());
  }

  @GetMapping("/api/stats/user/trend")
  public Result<StatsTrendVO> getUserTrend(@RequestParam(required = false) Integer days) {
    return Result.success(statsService.getUserTrend(days));
  }

  @GetMapping("/api/admin/stats/overview")
  public Result<StatsOverviewVO> getAdminOverview() {
    return Result.success(statsService.getAdminOverview());
  }

  @GetMapping("/api/admin/stats/format-distribution")
  public Result<FormatDistributionStatsVO> getAdminFormatDistribution() {
    return Result.success(statsService.getAdminFormatDistribution());
  }

  @GetMapping("/api/admin/stats/trend")
  public Result<StatsTrendVO> getAdminTrend(@RequestParam(required = false) Integer days) {
    return Result.success(statsService.getAdminTrend(days));
  }
}
