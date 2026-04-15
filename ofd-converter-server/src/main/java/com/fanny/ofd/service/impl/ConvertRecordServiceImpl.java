package com.fanny.ofd.service.impl;

import com.fanny.ofd.common.exception.BusinessException;
import com.fanny.ofd.dto.record.RecordQueryDTO;
import com.fanny.ofd.entity.ConvertRecord;
import com.fanny.ofd.mapper.ConvertRecordMapper;
import com.fanny.ofd.security.LoginUser;
import com.fanny.ofd.security.SecurityUserContext;
import com.fanny.ofd.service.ConvertRecordService;
import com.fanny.ofd.vo.common.PageResult;
import com.fanny.ofd.vo.record.ConvertRecordVO;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class ConvertRecordServiceImpl implements ConvertRecordService {

  private static final Set<String> ALLOWED_FORMATS = Set.of(
    "ofd", "pdf", "txt", "doc", "docx", "xls", "xlsx", "png", "jpg", "jpeg"
  );

  private final ConvertRecordMapper convertRecordMapper;

  public ConvertRecordServiceImpl(ConvertRecordMapper convertRecordMapper) {
    this.convertRecordMapper = convertRecordMapper;
  }

  @Override
  public PageResult<ConvertRecordVO> page(RecordQueryDTO queryDTO) {
    LoginUser loginUser = SecurityUserContext.getLoginUser();
    boolean isAdmin = isAdmin(loginUser);

    int pageNum = queryDTO.getPageNum() == null || queryDTO.getPageNum() < 1 ? 1 : queryDTO.getPageNum();
    int pageSize = queryDTO.getPageSize() == null || queryDTO.getPageSize() < 1 ? 10 : Math.min(queryDTO.getPageSize(), 100);
    String sourceFormat = normalizeFormat(queryDTO.getSourceFormat());
    String targetFormat = normalizeFormat(queryDTO.getTargetFormat());
    LocalDateTime startTime = parseStartTime(queryDTO.getStartTime());
    LocalDateTime endTime = parseEndTime(queryDTO.getEndTime());

    long total = convertRecordMapper.countByCondition(
      loginUser.getUser().getId(),
      isAdmin,
      sourceFormat,
      targetFormat,
      startTime,
      endTime
    );

    List<ConvertRecordVO> list = convertRecordMapper.selectByCondition(
      loginUser.getUser().getId(),
      isAdmin,
      sourceFormat,
      targetFormat,
      startTime,
      endTime,
      (pageNum - 1) * pageSize,
      pageSize
    ).stream().map(this::toVO).collect(Collectors.toList());

    return new PageResult<>(total, pageNum, pageSize, list);
  }

  @Override
  public ConvertRecordVO getById(Long id) {
    return toVO(loadAuthorizedRecord(id));
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void delete(Long id) {
    loadAuthorizedRecord(id);
    convertRecordMapper.markDeletedById(id);
  }

  private ConvertRecord loadAuthorizedRecord(Long id) {
    ConvertRecord record = convertRecordMapper.selectById(id);
    if (record == null) {
      throw new BusinessException(404, "转换记录不存在");
    }
    LoginUser loginUser = SecurityUserContext.getLoginUser();
    if (!isAdmin(loginUser) && !record.getUserId().equals(loginUser.getUser().getId())) {
      throw new BusinessException(403, "无权访问该转换记录");
    }
    return record;
  }

  private ConvertRecordVO toVO(ConvertRecord record) {
    return ConvertRecordVO.builder()
      .id(record.getId())
      .taskId(record.getTaskId())
      .taskNo(record.getTaskNo())
      .userId(record.getUserId())
      .sourceFileId(record.getSourceFileId())
      .resultFileId(record.getResultFileId())
      .fileName(record.getFileName())
      .sourceFormat(record.getSourceFormat())
      .targetFormat(record.getTargetFormat())
      .taskStatus(record.getTaskStatus())
      .downloadLink(record.getDownloadLink())
      .sourceFileSize(record.getSourceFileSize())
      .resultFileSize(record.getResultFileSize())
      .failReason(record.getFailReason())
      .convertedTime(record.getConvertedTime())
      .expireTime(record.getExpireTime())
      .build();
  }

  private boolean isAdmin(LoginUser loginUser) {
    return "ADMIN".equalsIgnoreCase(loginUser.getUser().getRole());
  }

  private String normalizeFormat(String format) {
    if (!StringUtils.hasText(format)) {
      return null;
    }
    String value = format.trim().toLowerCase(Locale.ROOT);
    if (!ALLOWED_FORMATS.contains(value)) {
      throw new BusinessException(400, "格式筛选不合法");
    }
    return value;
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
}
