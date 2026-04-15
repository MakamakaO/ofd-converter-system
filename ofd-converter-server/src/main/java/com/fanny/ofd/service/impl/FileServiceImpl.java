package com.fanny.ofd.service.impl;

import com.fanny.ofd.common.exception.BusinessException;
import com.fanny.ofd.dto.file.FileQueryDTO;
import com.fanny.ofd.entity.FileInfo;
import com.fanny.ofd.mapper.FileInfoMapper;
import com.fanny.ofd.security.LoginUser;
import com.fanny.ofd.security.SecurityUserContext;
import com.fanny.ofd.service.FileService;
import com.fanny.ofd.util.FileTypeUtil;
import com.fanny.ofd.vo.file.FileInfoVO;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileServiceImpl implements FileService {

  private final FileInfoMapper fileInfoMapper;
  private final Path uploadDir;
  private final long maxSize;
  private final Set<String> allowedTypes;

  public FileServiceImpl(
    FileInfoMapper fileInfoMapper,
    @Value("${ofd.file.upload-dir}") String uploadDir,
    @Value("${ofd.file.max-size}") long maxSize,
    @Value("${ofd.file.allowed-types}") String allowedTypes
  ) {
    this.fileInfoMapper = fileInfoMapper;
    this.uploadDir = Paths.get(uploadDir);
    this.maxSize = maxSize;
    this.allowedTypes = Arrays.stream(allowedTypes.toLowerCase().split(","))
      .map(String::trim)
      .collect(Collectors.toSet());
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public FileInfoVO upload(MultipartFile file) {
    if (file == null || file.isEmpty()) {
      throw new BusinessException(400, "上传文件不能为空");
    }
    if (file.getSize() > maxSize) {
      throw new BusinessException(400, "文件大小超过限制");
    }

    String originalFileName = file.getOriginalFilename();
    if (!StringUtils.hasText(originalFileName)) {
      throw new BusinessException(400, "原始文件名不能为空");
    }
    String ext = FileTypeUtil.getExtension(originalFileName);
    if (!FileTypeUtil.isAllowed(ext, allowedTypes)) {
      throw new BusinessException(400, "不支持的文件类型：" + ext);
    }

    String storedFileName = UUID.randomUUID().toString().replace("-", "") + "." + ext;
    Path targetPath = uploadDir.resolve(storedFileName).normalize();
    if (!targetPath.startsWith(uploadDir)) {
      throw new BusinessException(400, "非法文件路径");
    }

    try {
      Files.createDirectories(uploadDir);
      Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
    } catch (IOException e) {
      throw new BusinessException(500, "文件保存失败");
    }

    LoginUser loginUser = SecurityUserContext.getLoginUser();

    FileInfo fileInfo = new FileInfo();
    fileInfo.setUserId(loginUser.getUser().getId());
    fileInfo.setOriginalFileName(originalFileName);
    fileInfo.setStoredFileName(storedFileName);
    fileInfo.setFileExt(ext);
    fileInfo.setMimeType(StringUtils.hasText(file.getContentType()) ? file.getContentType() : "application/octet-stream");
    fileInfo.setFileSize(file.getSize());
    fileInfo.setFilePath(targetPath.toAbsolutePath().toString());
    fileInfo.setFileStatus("ACTIVE");
    fileInfoMapper.insert(fileInfo);

    return toVO(fileInfoMapper.selectById(fileInfo.getId()));
  }

  @Override
  public List<FileInfoVO> list(FileQueryDTO queryDTO) {
    LoginUser loginUser = SecurityUserContext.getLoginUser();
    boolean isAdmin = "ADMIN".equalsIgnoreCase(loginUser.getUser().getRole());
    String fileExt = queryDTO == null ? null : normalizeExt(queryDTO.getFileExt());
    return fileInfoMapper.selectByCondition(loginUser.getUser().getId(), isAdmin, fileExt)
      .stream()
      .map(this::toVO)
      .collect(Collectors.toList());
  }

  @Override
  public FileInfoVO getById(Long id) {
    return toVO(loadAuthorizedFile(id));
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void delete(Long id) {
    FileInfo fileInfo = loadAuthorizedFile(id);
    try {
      Files.deleteIfExists(Paths.get(fileInfo.getFilePath()));
    } catch (IOException e) {
      throw new BusinessException(500, "删除物理文件失败");
    }
    fileInfoMapper.markDeletedById(id);
  }

  @Override
  public Path getDownloadPath(Long id) {
    FileInfo fileInfo = loadAuthorizedFile(id);
    Path path = Paths.get(fileInfo.getFilePath());
    if (!Files.exists(path)) {
      throw new BusinessException(404, "文件不存在或已被删除");
    }
    return path;
  }

  @Override
  public FileInfoVO getAuthorizedFileInfo(Long id) {
    return toVO(loadAuthorizedFile(id));
  }

  private FileInfo loadAuthorizedFile(Long id) {
    FileInfo fileInfo = fileInfoMapper.selectById(id);
    if (fileInfo == null) {
      throw new BusinessException(404, "文件不存在");
    }
    LoginUser loginUser = SecurityUserContext.getLoginUser();
    boolean isAdmin = "ADMIN".equalsIgnoreCase(loginUser.getUser().getRole());
    if (!isAdmin && !fileInfo.getUserId().equals(loginUser.getUser().getId())) {
      throw new BusinessException(403, "无权访问该文件");
    }
    return fileInfo;
  }

  private FileInfoVO toVO(FileInfo fileInfo) {
    return FileInfoVO.builder()
      .id(fileInfo.getId())
      .userId(fileInfo.getUserId())
      .originalFileName(fileInfo.getOriginalFileName())
      .storedFileName(fileInfo.getStoredFileName())
      .fileExt(fileInfo.getFileExt())
      .mimeType(fileInfo.getMimeType())
      .fileSize(fileInfo.getFileSize())
      .filePath(fileInfo.getFilePath())
      .fileStatus(fileInfo.getFileStatus())
      .createdTime(fileInfo.getCreatedTime())
      .build();
  }

  private String normalizeExt(String fileExt) {
    if (!StringUtils.hasText(fileExt)) {
      return null;
    }
    String ext = fileExt.trim().toLowerCase();
    if (!allowedTypes.contains(ext)) {
      throw new BusinessException(400, "筛选文件类型不合法");
    }
    return ext;
  }
}
