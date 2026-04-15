package com.fanny.ofd.service.impl;

import com.fanny.ofd.dto.admin.AdminFileQueryDTO;
import com.fanny.ofd.mapper.FileInfoMapper;
import com.fanny.ofd.service.AdminFileService;
import com.fanny.ofd.service.FileService;
import com.fanny.ofd.vo.admin.AdminFileVO;
import com.fanny.ofd.vo.common.PageResult;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class AdminFileServiceImpl implements AdminFileService {

  private final FileInfoMapper fileInfoMapper;
  private final FileService fileService;

  public AdminFileServiceImpl(FileInfoMapper fileInfoMapper, FileService fileService) {
    this.fileInfoMapper = fileInfoMapper;
    this.fileService = fileService;
  }

  @Override
  public PageResult<AdminFileVO> page(AdminFileQueryDTO queryDTO) {
    int pageNum = normalizePageNum(queryDTO.getPageNum());
    int pageSize = normalizePageSize(queryDTO.getPageSize());
    String keyword = trimToNull(queryDTO.getKeyword());
    String fileExt = normalizeFileExt(queryDTO.getFileExt());
    String username = trimToNull(queryDTO.getUsername());

    long total = fileInfoMapper.countByAdminCondition(keyword, fileExt, username);
    List<AdminFileVO> list = fileInfoMapper.selectByAdminCondition(keyword, fileExt, username, (pageNum - 1) * pageSize, pageSize);
    return new PageResult<>(total, pageNum, pageSize, list);
  }

  @Override
  public void delete(Long id) {
    fileService.delete(id);
  }

  private int normalizePageNum(Integer pageNum) {
    return pageNum == null || pageNum < 1 ? 1 : pageNum;
  }

  private int normalizePageSize(Integer pageSize) {
    return pageSize == null || pageSize < 1 ? 10 : Math.min(pageSize, 100);
  }

  private String normalizeFileExt(String fileExt) {
    return StringUtils.hasText(fileExt) ? fileExt.trim().toLowerCase(Locale.ROOT) : null;
  }

  private String trimToNull(String value) {
    return StringUtils.hasText(value) ? value.trim() : null;
  }
}
