package com.fanny.ofd.mapper;

import com.fanny.ofd.vo.stats.FormatDistributionItemVO;
import com.fanny.ofd.vo.stats.StatsOverviewVO;
import com.fanny.ofd.vo.stats.TrendPointVO;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface StatsMapper {

  StatsOverviewVO selectUserOverview(@Param("userId") Long userId);

  StatsOverviewVO selectSystemOverview();

  List<FormatDistributionItemVO> selectFormatDistribution();

  List<TrendPointVO> selectUserTrend(
    @Param("userId") Long userId,
    @Param("startTime") LocalDateTime startTime
  );

  List<TrendPointVO> selectSystemTrend(@Param("startTime") LocalDateTime startTime);
}
