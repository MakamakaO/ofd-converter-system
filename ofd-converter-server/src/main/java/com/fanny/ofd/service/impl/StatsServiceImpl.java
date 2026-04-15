package com.fanny.ofd.service.impl;

import com.fanny.ofd.common.exception.BusinessException;
import com.fanny.ofd.mapper.StatsMapper;
import com.fanny.ofd.security.LoginUser;
import com.fanny.ofd.security.SecurityUserContext;
import com.fanny.ofd.service.StatsService;
import com.fanny.ofd.vo.stats.FormatDistributionItemVO;
import com.fanny.ofd.vo.stats.FormatDistributionStatsVO;
import com.fanny.ofd.vo.stats.StatsOverviewVO;
import com.fanny.ofd.vo.stats.StatsTrendVO;
import com.fanny.ofd.vo.stats.TrendPointVO;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class StatsServiceImpl implements StatsService {

  private final StatsMapper statsMapper;

  public StatsServiceImpl(StatsMapper statsMapper) {
    this.statsMapper = statsMapper;
  }

  @Override
  public StatsOverviewVO getUserOverview() {
    LoginUser loginUser = SecurityUserContext.getLoginUser();
    return normalizeOverview(statsMapper.selectUserOverview(loginUser.getUser().getId()));
  }

  @Override
  public StatsTrendVO getUserTrend(Integer days) {
    LoginUser loginUser = SecurityUserContext.getLoginUser();
    int normalizedDays = normalizeDays(days);
    LocalDate startDate = LocalDate.now().minusDays(normalizedDays - 1L);
    List<TrendPointVO> points = statsMapper.selectUserTrend(
      loginUser.getUser().getId(),
      startDate.atStartOfDay()
    );
    return buildTrendVO(normalizedDays, points, startDate);
  }

  @Override
  public StatsOverviewVO getAdminOverview() {
    return normalizeOverview(statsMapper.selectSystemOverview());
  }

  @Override
  public FormatDistributionStatsVO getAdminFormatDistribution() {
    List<FormatDistributionItemVO> items = statsMapper.selectFormatDistribution();
    List<String> labels = new ArrayList<>();
    List<Long> totalCounts = new ArrayList<>();
    List<Long> successCounts = new ArrayList<>();
    List<Long> failedCounts = new ArrayList<>();

    for (FormatDistributionItemVO item : items) {
      labels.add(item.getSourceFormat() + " -> " + item.getTargetFormat());
      totalCounts.add(defaultLong(item.getTotalCount()));
      successCounts.add(defaultLong(item.getSuccessCount()));
      failedCounts.add(defaultLong(item.getFailedCount()));
    }

    return FormatDistributionStatsVO.builder()
      .labels(labels)
      .totalCounts(totalCounts)
      .successCounts(successCounts)
      .failedCounts(failedCounts)
      .items(items)
      .build();
  }

  @Override
  public StatsTrendVO getAdminTrend(Integer days) {
    int normalizedDays = normalizeDays(days);
    LocalDate startDate = LocalDate.now().minusDays(normalizedDays - 1L);
    List<TrendPointVO> points = statsMapper.selectSystemTrend(startDate.atStartOfDay());
    return buildTrendVO(normalizedDays, points, startDate);
  }

  private StatsOverviewVO normalizeOverview(StatsOverviewVO overview) {
    if (overview == null) {
      return StatsOverviewVO.builder()
        .totalCount(0L)
        .successCount(0L)
        .failedCount(0L)
        .successRate(0D)
        .totalSourceFileSize(0L)
        .totalResultFileSize(0L)
        .build();
    }
    overview.setTotalCount(defaultLong(overview.getTotalCount()));
    overview.setSuccessCount(defaultLong(overview.getSuccessCount()));
    overview.setFailedCount(defaultLong(overview.getFailedCount()));
    overview.setSuccessRate(overview.getSuccessRate() == null ? 0D : overview.getSuccessRate());
    overview.setTotalSourceFileSize(defaultLong(overview.getTotalSourceFileSize()));
    overview.setTotalResultFileSize(defaultLong(overview.getTotalResultFileSize()));
    return overview;
  }

  private StatsTrendVO buildTrendVO(int days, List<TrendPointVO> dbPoints, LocalDate startDate) {
    Map<LocalDate, TrendPointVO> pointMap = new LinkedHashMap<>();
    for (TrendPointVO point : dbPoints) {
      pointMap.put(point.getDate(), point);
    }

    List<String> dates = new ArrayList<>();
    List<Long> totalCounts = new ArrayList<>();
    List<Long> successCounts = new ArrayList<>();
    List<Long> failedCounts = new ArrayList<>();
    List<TrendPointVO> points = new ArrayList<>();

    for (int i = 0; i < days; i++) {
      LocalDate currentDate = startDate.plusDays(i);
      TrendPointVO point = pointMap.getOrDefault(
        currentDate,
        TrendPointVO.builder()
          .date(currentDate)
          .totalCount(0L)
          .successCount(0L)
          .failedCount(0L)
          .build()
      );

      dates.add(currentDate.toString());
      totalCounts.add(defaultLong(point.getTotalCount()));
      successCounts.add(defaultLong(point.getSuccessCount()));
      failedCounts.add(defaultLong(point.getFailedCount()));
      points.add(TrendPointVO.builder()
        .date(currentDate)
        .totalCount(defaultLong(point.getTotalCount()))
        .successCount(defaultLong(point.getSuccessCount()))
        .failedCount(defaultLong(point.getFailedCount()))
        .build());
    }

    return StatsTrendVO.builder()
      .days(days)
      .dates(dates)
      .totalCounts(totalCounts)
      .successCounts(successCounts)
      .failedCounts(failedCounts)
      .points(points)
      .build();
  }

  private int normalizeDays(Integer days) {
    if (days == null) {
      return 7;
    }
    if (days != 7 && days != 30) {
      throw new BusinessException(400, "days 仅支持 7 或 30");
    }
    return days;
  }

  private long defaultLong(Long value) {
    return value == null ? 0L : value;
  }
}
