package com.fanny.ofd.service.impl;

import com.fanny.ofd.common.exception.BusinessException;
import com.fanny.ofd.dto.admin.CleanupExecutionLogQueryDTO;
import com.fanny.ofd.entity.CleanupExecutionLog;
import com.fanny.ofd.mapper.CleanupExecutionLogMapper;
import com.fanny.ofd.service.CleanupExecutionLogService;
import com.fanny.ofd.vo.admin.CleanupExecutionLogVO;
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
public class CleanupExecutionLogServiceImpl implements CleanupExecutionLogService {

  private final CleanupExecutionLogMapper cleanupExecutionLogMapper;

  public CleanupExecutionLogServiceImpl(CleanupExecutionLogMapper cleanupExecutionLogMapper) {
    this.cleanupExecutionLogMapper = cleanupExecutionLogMapper;
  }

  @Override
  public void save(CleanupExecutionLog cleanupExecutionLog) {
    cleanupExecutionLogMapper.insert(cleanupExecutionLog);
  }

  @Override
  public PageResult<CleanupExecutionLogVO> page(CleanupExecutionLogQueryDTO queryDTO) {
    int pageNum = queryDTO.getPageNum() == null || queryDTO.getPageNum() < 1 ? 1 : queryDTO.getPageNum();
    int pageSize = queryDTO.getPageSize() == null || queryDTO.getPageSize() < 1 ? 10 : Math.min(queryDTO.getPageSize(), 100);
    String triggerType = normalizeTriggerType(queryDTO.getTriggerType());
    String status = normalizeStatus(queryDTO.getStatus());
    LocalDateTime startTime = parseStartTime(queryDTO.getStartTime());
    LocalDateTime endTime = parseEndTime(queryDTO.getEndTime());

    long total = defaultLong(cleanupExecutionLogMapper.countByCondition(triggerType, status, startTime, endTime));
    List<CleanupExecutionLogVO> list = cleanupExecutionLogMapper
      .selectByCondition(triggerType, status, startTime, endTime, (pageNum - 1) * pageSize, pageSize)
      .stream()
      .map(this::toVO)
      .toList();

    return new PageResult<>(total, pageNum, pageSize, list);
  }

  private CleanupExecutionLogVO toVO(CleanupExecutionLog log) {
    return CleanupExecutionLogVO.builder()
      .id(log.getId())
      .triggerType(log.getTriggerType())
      .triggerUserId(log.getTriggerUserId())
      .triggerUsername(log.getTriggerUsername())
      .retentionDays(log.getRetentionDays())
      .expireBefore(log.getExpireBefore())
      .cleanedRecordCount(log.getCleanedRecordCount())
      .cleanedFileCount(log.getCleanedFileCount())
      .failedFileCount(log.getFailedFileCount())
      .status(log.getStatus())
      .message(log.getMessage())
      .startTime(log.getStartTime())
      .finishTime(log.getFinishTime())
      .durationMs(log.getDurationMs())
      .createTime(log.getCreateTime())
      .build();
  }

  private String normalizeTriggerType(String triggerType) {
    if (!StringUtils.hasText(triggerType)) {
      return null;
    }
    String normalized = triggerType.trim().toUpperCase(Locale.ROOT);
    if (!List.of("MANUAL", "SCHEDULED").contains(normalized)) {
      throw new BusinessException(400, "触发方式筛选不合法");
    }
    return normalized;
  }

  private String normalizeStatus(String status) {
    if (!StringUtils.hasText(status)) {
      return null;
    }
    String normalized = status.trim().toUpperCase(Locale.ROOT);
    if (!List.of("SUCCESS", "FAILED").contains(normalized)) {
      throw new BusinessException(400, "执行状态筛选不合法");
    }
    return normalized;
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

  private long defaultLong(Long value) {
    return value == null ? 0L : value;
  }
}
