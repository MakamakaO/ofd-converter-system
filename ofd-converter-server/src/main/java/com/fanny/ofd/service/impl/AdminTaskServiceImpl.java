package com.fanny.ofd.service.impl;

import com.fanny.ofd.common.exception.BusinessException;
import com.fanny.ofd.dto.admin.AdminTaskQueryDTO;
import com.fanny.ofd.mapper.ConvertTaskMapper;
import com.fanny.ofd.service.AdminTaskService;
import com.fanny.ofd.vo.admin.AdminTaskVO;
import com.fanny.ofd.vo.common.PageResult;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class AdminTaskServiceImpl implements AdminTaskService {

  private final ConvertTaskMapper convertTaskMapper;

  public AdminTaskServiceImpl(ConvertTaskMapper convertTaskMapper) {
    this.convertTaskMapper = convertTaskMapper;
  }

  @Override
  public PageResult<AdminTaskVO> page(AdminTaskQueryDTO queryDTO) {
    int pageNum = normalizePageNum(queryDTO.getPageNum());
    int pageSize = normalizePageSize(queryDTO.getPageSize());
    String taskStatus = normalizeTaskStatus(queryDTO.getTaskStatus());
    String sourceFormat = normalizeFormat(queryDTO.getSourceFormat());
    String targetFormat = normalizeFormat(queryDTO.getTargetFormat());
    String username = trimToNull(queryDTO.getUsername());
    String taskNo = trimToNull(queryDTO.getTaskNo());

    long total = convertTaskMapper.countByAdminCondition(taskStatus, sourceFormat, targetFormat, username, taskNo);
    List<AdminTaskVO> list = convertTaskMapper.selectByAdminCondition(
      taskStatus,
      sourceFormat,
      targetFormat,
      username,
      taskNo,
      (pageNum - 1) * pageSize,
      pageSize
    );
    return new PageResult<>(total, pageNum, pageSize, list);
  }

  private int normalizePageNum(Integer pageNum) {
    return pageNum == null || pageNum < 1 ? 1 : pageNum;
  }

  private int normalizePageSize(Integer pageSize) {
    return pageSize == null || pageSize < 1 ? 10 : Math.min(pageSize, 100);
  }

  private String normalizeTaskStatus(String taskStatus) {
    if (!StringUtils.hasText(taskStatus)) {
      return null;
    }
    String normalized = taskStatus.trim().toUpperCase(Locale.ROOT);
    if (!List.of("WAITING", "PROCESSING", "SUCCESS", "FAILED").contains(normalized)) {
      throw new BusinessException(400, "任务状态筛选不合法");
    }
    return normalized;
  }

  private String normalizeFormat(String format) {
    return StringUtils.hasText(format) ? format.trim().toLowerCase(Locale.ROOT) : null;
  }

  private String trimToNull(String value) {
    return StringUtils.hasText(value) ? value.trim() : null;
  }
}
