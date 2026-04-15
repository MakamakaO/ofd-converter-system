package com.fanny.ofd.service.impl;

import com.fanny.ofd.common.exception.BusinessException;
import com.fanny.ofd.dto.admin.SysLogQueryDTO;
import com.fanny.ofd.entity.SysLog;
import com.fanny.ofd.mapper.SysLogMapper;
import com.fanny.ofd.service.SysLogService;
import com.fanny.ofd.vo.admin.SysLogStatsItemVO;
import com.fanny.ofd.vo.admin.SysLogStatsVO;
import com.fanny.ofd.vo.admin.SysLogVO;
import com.fanny.ofd.vo.common.PageResult;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class SysLogServiceImpl implements SysLogService {

  private final SysLogMapper sysLogMapper;

  public SysLogServiceImpl(SysLogMapper sysLogMapper) {
    this.sysLogMapper = sysLogMapper;
  }

  @Override
  public void record(SysLog sysLog) {
    sysLogMapper.insert(sysLog);
  }

  @Override
  public PageResult<SysLogVO> page(SysLogQueryDTO queryDTO) {
    int pageNum = normalizePageNum(queryDTO.getPageNum());
    int pageSize = normalizePageSize(queryDTO.getPageSize());
    String module = StringUtils.hasText(queryDTO.getModule()) ? queryDTO.getModule().trim().toUpperCase(Locale.ROOT) : null;
    String operation = normalizeOperation(queryDTO.getOperation());
    String status = normalizeStatus(queryDTO.getStatus());
    String username = trimToNull(queryDTO.getUsername());
    LocalDateTime startTime = parseStartTime(queryDTO.getStartTime());
    LocalDateTime endTime = parseEndTime(queryDTO.getEndTime());

    long total = sysLogMapper.countByCondition(module, operation, status, username, startTime, endTime);
    List<SysLogVO> list = sysLogMapper.selectByCondition(module, operation, status, username, startTime, endTime, (pageNum - 1) * pageSize, pageSize);
    return new PageResult<>(total, pageNum, pageSize, list);
  }

  @Override
  public SysLogStatsVO stats(SysLogQueryDTO queryDTO) {
    String operation = normalizeOperation(queryDTO.getOperation());
    LocalDateTime startTime = parseStartTime(queryDTO.getStartTime());
    LocalDateTime endTime = parseEndTime(queryDTO.getEndTime());

    long totalCount = defaultLong(sysLogMapper.countStats(operation, startTime, endTime));
    long successCount = defaultLong(sysLogMapper.countStatsByStatus(operation, "SUCCESS", startTime, endTime));
    long failedCount = defaultLong(sysLogMapper.countStatsByStatus(operation, "FAILED", startTime, endTime));
    List<SysLogStatsItemVO> items = sysLogMapper.selectStatsByOperation(operation, startTime, endTime)
      .stream()
      .map(item -> SysLogStatsItemVO.builder()
        .operation(item.getOperation())
        .totalCount(defaultLong(item.getTotalCount()))
        .successCount(defaultLong(item.getSuccessCount()))
        .failedCount(defaultLong(item.getFailedCount()))
        .build())
      .toList();

    return SysLogStatsVO.builder()
      .totalCount(totalCount)
      .successCount(successCount)
      .failedCount(failedCount)
      .items(items)
      .build();
  }

  private int normalizePageNum(Integer pageNum) {
    return pageNum == null || pageNum < 1 ? 1 : pageNum;
  }

  private int normalizePageSize(Integer pageSize) {
    return pageSize == null || pageSize < 1 ? 10 : Math.min(pageSize, 100);
  }

  private String normalizeStatus(String status) {
    if (!StringUtils.hasText(status)) {
      return null;
    }
    String normalized = status.trim().toUpperCase(Locale.ROOT);
    if (!List.of("SUCCESS", "FAILED").contains(normalized)) {
      throw new BusinessException(400, "日志状态筛选不合法");
    }
    return normalized;
  }

  private String normalizeOperation(String operation) {
    return trimToNull(operation) == null ? null : operation.trim().toUpperCase(Locale.ROOT);
  }

  private LocalDateTime parseStartTime(String value) {
    if (!StringUtils.hasText(value)) {
      return null;
    }
    try {
      return LocalDate.parse(value).atStartOfDay();
    } catch (DateTimeParseException e) {
      throw new BusinessException(400, "开始时间格式错误，要求 yyyy-MM-dd");
    }
  }

  private LocalDateTime parseEndTime(String value) {
    if (!StringUtils.hasText(value)) {
      return null;
    }
    try {
      return LocalDate.parse(value).atTime(LocalTime.MAX);
    } catch (DateTimeParseException e) {
      throw new BusinessException(400, "结束时间格式错误，要求 yyyy-MM-dd");
    }
  }

  private String trimToNull(String value) {
    return StringUtils.hasText(value) ? value.trim() : null;
  }

  private long defaultLong(Long value) {
    return value == null ? 0L : value;
  }
}
