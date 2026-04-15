package com.fanny.ofd.service.impl;

import com.fanny.ofd.common.exception.BusinessException;
import com.fanny.ofd.dto.task.CreateTaskRequest;
import com.fanny.ofd.dto.task.TaskQueryDTO;
import com.fanny.ofd.entity.ConvertTask;
import com.fanny.ofd.entity.FileInfo;
import com.fanny.ofd.mapper.ConvertTaskMapper;
import com.fanny.ofd.mapper.FileInfoMapper;
import com.fanny.ofd.security.LoginUser;
import com.fanny.ofd.security.SecurityUserContext;
import com.fanny.ofd.service.ConvertTaskService;
import com.fanny.ofd.service.SysConfigService;
import com.fanny.ofd.task.ConvertTaskAsyncProcessor;
import com.fanny.ofd.vo.task.ConvertTaskVO;
import com.fanny.ofd.vo.task.CreateTaskResultVO;
import com.fanny.ofd.util.FileTypeUtil;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Locale;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class ConvertTaskServiceImpl implements ConvertTaskService {

  private final ConvertTaskMapper convertTaskMapper;
  private final FileInfoMapper fileInfoMapper;
  private final ConvertTaskAsyncProcessor convertTaskAsyncProcessor;
  private final SysConfigService sysConfigService;
  private final Path uploadDir;
  private final long maxFileSize;
  private final Set<String> allowedTypes;

  public ConvertTaskServiceImpl(
    ConvertTaskMapper convertTaskMapper,
    FileInfoMapper fileInfoMapper,
    ConvertTaskAsyncProcessor convertTaskAsyncProcessor,
    SysConfigService sysConfigService,
    @Value("${ofd.file.upload-dir}") String uploadDir,
    @Value("${ofd.file.max-size}") long maxFileSize,
    @Value("${ofd.file.allowed-types}") String allowedTypes
  ) {
    this.convertTaskMapper = convertTaskMapper;
    this.fileInfoMapper = fileInfoMapper;
    this.convertTaskAsyncProcessor = convertTaskAsyncProcessor;
    this.sysConfigService = sysConfigService;
    this.uploadDir = Paths.get(uploadDir);
    this.maxFileSize = maxFileSize;
    this.allowedTypes = parseAllowedTypes(allowedTypes);
  }

  @Override
  public CreateTaskResultVO createTask(CreateTaskRequest request) {
    LoginUser loginUser = SecurityUserContext.getLoginUser();
    FileInfo sourceFile = loadAuthorizedSourceFile(request.getSourceFileId(), loginUser);

    String sourceFormat = sourceFile.getFileExt().toLowerCase(Locale.ROOT);
    String targetFormat = normalizeTargetFormat(request.getTargetFormat());
    if ("zip".equals(sourceFormat)) {
      return createBatchTasksFromZip(sourceFile, loginUser, targetFormat);
    }

    ConvertTaskVO task = createSingleTask(sourceFile, loginUser.getUser().getId(), targetFormat);
    return CreateTaskResultVO.builder()
      .batch(false)
      .createdCount(1)
      .skippedCount(0)
      .skippedFiles(List.of())
      .task(task)
      .tasks(List.of(task))
      .build();
  }

  @Override
  public List<ConvertTaskVO> list(TaskQueryDTO queryDTO) {
    LoginUser loginUser = SecurityUserContext.getLoginUser();
    boolean isAdmin = isAdmin(loginUser);
    String taskStatus = normalizeStatus(queryDTO == null ? null : queryDTO.getTaskStatus());
    String targetFormat = normalizeNullableTargetFormat(queryDTO == null ? null : queryDTO.getTargetFormat());

    return convertTaskMapper.selectByCondition(loginUser.getUser().getId(), isAdmin, taskStatus, targetFormat)
      .stream()
      .map(this::toVO)
      .collect(Collectors.toList());
  }

  @Override
  public ConvertTaskVO getById(Long id) {
    return toVO(loadAuthorizedTask(id));
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void delete(Long id) {
    ConvertTask task = loadAuthorizedTask(id);
    if ("PROCESSING".equals(task.getTaskStatus())) {
      throw new BusinessException(400, "处理中任务不允许删除");
    }
    convertTaskMapper.markDeletedById(id);
  }

  private ConvertTask loadAuthorizedTask(Long id) {
    ConvertTask task = convertTaskMapper.selectById(id);
    if (task == null) {
      throw new BusinessException(404, "任务不存在");
    }

    LoginUser loginUser = SecurityUserContext.getLoginUser();
    if (!isAdmin(loginUser) && !task.getUserId().equals(loginUser.getUser().getId())) {
      throw new BusinessException(403, "无权访问该任务");
    }
    return task;
  }

  private FileInfo loadAuthorizedSourceFile(Long sourceFileId, LoginUser loginUser) {
    FileInfo fileInfo = fileInfoMapper.selectById(sourceFileId);
    if (fileInfo == null) {
      throw new BusinessException(404, "源文件不存在");
    }
    if (!isAdmin(loginUser) && !fileInfo.getUserId().equals(loginUser.getUser().getId())) {
      throw new BusinessException(403, "无权使用该文件创建任务");
    }
    return fileInfo;
  }

  private CreateTaskResultVO createBatchTasksFromZip(FileInfo zipFile, LoginUser loginUser, String targetFormat) {
    if (!isBatchUploadEnabled()) {
      throw new BusinessException(400, "系统未开启批量任务功能");
    }

    List<String> skippedFiles = new ArrayList<>();
    List<ConvertTaskVO> createdTasks = new ArrayList<>();

    try {
      Files.createDirectories(uploadDir.resolve("batch-extract"));
      BatchExtractResult batchExtractResult = extractZipEntries(zipFile);
      for (FileInfo extractedFile : batchExtractResult.files()) {
        String sourceFormat = normalizeSourceFormat(extractedFile.getFileExt());
        if (sourceFormat.equals(targetFormat)) {
          skippedFiles.add(extractedFile.getOriginalFileName() + "：源格式与目标格式相同");
          continue;
        }
        createdTasks.add(createSingleTask(extractedFile, loginUser.getUser().getId(), targetFormat));
      }
      skippedFiles.addAll(batchExtractResult.skippedFiles());
    } catch (IOException e) {
      throw new BusinessException(500, "解压并创建批量任务失败：" + e.getMessage());
    }

    if (createdTasks.isEmpty()) {
      throw new BusinessException(400, "压缩包中没有可创建任务的合法文件");
    }

    return CreateTaskResultVO.builder()
      .batch(true)
      .createdCount(createdTasks.size())
      .skippedCount(skippedFiles.size())
      .skippedFiles(skippedFiles)
      .task(createdTasks.get(0))
      .tasks(createdTasks)
      .build();
  }

  private ConvertTaskVO createSingleTask(FileInfo sourceFile, Long userId, String targetFormat) {
    String sourceFormat = normalizeSourceFormat(sourceFile.getFileExt());
    if (sourceFormat.equals(targetFormat)) {
      throw new BusinessException(400, "源格式与目标格式不能相同");
    }

    ConvertTask task = new ConvertTask();
    task.setTaskNo(generateTaskNo());
    task.setUserId(userId);
    task.setSourceFileId(sourceFile.getId());
    task.setSourceFormat(sourceFormat);
    task.setTargetFormat(targetFormat);
    task.setTaskStatus("WAITING");
    task.setFailReason("");
    task.setResultFilePath("");
    task.setDurationMs(0L);
    convertTaskMapper.insert(task);
    convertTaskAsyncProcessor.processTask(task.getId());
    return toVO(convertTaskMapper.selectById(task.getId()));
  }

  private ConvertTaskVO toVO(ConvertTask task) {
    FileInfo sourceFile = fileInfoMapper.selectById(task.getSourceFileId());
    FileInfo resultFile = task.getResultFileId() == null ? null : fileInfoMapper.selectById(task.getResultFileId());

    return ConvertTaskVO.builder()
      .id(task.getId())
      .taskNo(task.getTaskNo())
      .userId(task.getUserId())
      .sourceFileId(task.getSourceFileId())
      .resultFileId(task.getResultFileId())
      .sourceFormat(task.getSourceFormat())
      .targetFormat(task.getTargetFormat())
      .taskStatus(task.getTaskStatus())
      .failReason(task.getFailReason())
      .resultFilePath(task.getResultFilePath())
      .sourceFileName(sourceFile == null ? null : sourceFile.getOriginalFileName())
      .resultFileName(resultFile == null ? null : resultFile.getOriginalFileName())
      .submitTime(task.getSubmitTime())
      .startTime(task.getStartTime())
      .finishTime(task.getFinishTime())
      .durationMs(task.getDurationMs())
      .build();
  }

  private boolean isAdmin(LoginUser loginUser) {
    return "ADMIN".equalsIgnoreCase(loginUser.getUser().getRole());
  }

  private String generateTaskNo() {
    return "TASK" + UUID.randomUUID().toString().replace("-", "").substring(0, 20).toUpperCase(Locale.ROOT);
  }

  private String normalizeTargetFormat(String targetFormat) {
    if (!StringUtils.hasText(targetFormat)) {
      throw new BusinessException(400, "目标格式不能为空");
    }
    String format = targetFormat.trim().toLowerCase(Locale.ROOT);
    return switch (format) {
      case "word", "doc", "docx" -> "docx";
      case "excel", "xls", "xlsx" -> "xlsx";
      case "jpeg" -> "jpg";
      case "ofd", "pdf", "txt", "png", "jpg" -> format;
      default -> throw new BusinessException(400, "目标格式不支持");
    };
  }

  private String normalizeSourceFormat(String sourceFormat) {
    if (!StringUtils.hasText(sourceFormat)) {
      return "";
    }
    String format = sourceFormat.trim().toLowerCase(Locale.ROOT);
    return switch (format) {
      case "doc", "docx" -> "docx";
      case "xls", "xlsx" -> "xlsx";
      case "jpeg" -> "jpg";
      default -> format;
    };
  }

  private String normalizeNullableTargetFormat(String targetFormat) {
    return StringUtils.hasText(targetFormat) ? normalizeTargetFormat(targetFormat) : null;
  }

  private String normalizeStatus(String taskStatus) {
    if (!StringUtils.hasText(taskStatus)) {
      return null;
    }
    String status = taskStatus.trim().toUpperCase(Locale.ROOT);
    if (!List.of("WAITING", "PROCESSING", "SUCCESS", "FAILED").contains(status)) {
      throw new BusinessException(400, "任务状态筛选不合法");
    }
    return status;
  }

  private boolean isBatchUploadEnabled() {
    String configValue = sysConfigService.getEnabledConfigValue("upload.batch.enabled");
    return configValue == null || Boolean.parseBoolean(configValue);
  }

  private BatchExtractResult extractZipEntries(FileInfo zipFile) throws IOException {
    List<FileInfo> extractedFiles = new ArrayList<>();
    List<String> skippedFiles = new ArrayList<>();
    Path zipPath = Paths.get(zipFile.getFilePath()).normalize();
    if (!Files.exists(zipPath)) {
      throw new BusinessException(404, "压缩包文件不存在");
    }

    Path batchDir = uploadDir.resolve("batch-extract").resolve(UUID.randomUUID().toString().replace("-", "")).normalize();
    Files.createDirectories(batchDir);

    long totalExtractedSize = 0L;
    int entryCount = 0;
    try (InputStream inputStream = Files.newInputStream(zipPath); ZipInputStream zipInputStream = new ZipInputStream(inputStream)) {
      ZipEntry entry;
      while ((entry = zipInputStream.getNextEntry()) != null) {
        entryCount++;
        if (entryCount > 200) {
          throw new BusinessException(400, "压缩包文件数量过多，最多支持200个文件");
        }
        if (entry.isDirectory()) {
          continue;
        }

        String originalFileName = Paths.get(entry.getName()).getFileName().toString();
        if (!StringUtils.hasText(originalFileName) || originalFileName.startsWith(".")) {
          continue;
        }

        String extension = FileTypeUtil.getExtension(originalFileName);
        if (!FileTypeUtil.isAllowed(extension, allowedTypes) || "zip".equals(extension)) {
          skippedFiles.add(originalFileName + "：文件类型不支持");
          continue;
        }

        Path targetPath = batchDir.resolve(UUID.randomUUID().toString().replace("-", "") + "." + extension).normalize();
        if (!targetPath.startsWith(batchDir)) {
          throw new BusinessException(400, "压缩包内存在非法路径");
        }

        long fileSize = copyZipEntry(zipInputStream, targetPath);
        totalExtractedSize += fileSize;
        if (totalExtractedSize > maxFileSize * 4) {
          throw new BusinessException(400, "压缩包解压总大小超出限制");
        }

        FileInfo extractedFile = new FileInfo();
        extractedFile.setUserId(zipFile.getUserId());
        extractedFile.setOriginalFileName(originalFileName);
        extractedFile.setStoredFileName(targetPath.getFileName().toString());
        extractedFile.setFileExt(extension);
        extractedFile.setMimeType(resolveMimeType(extension));
        extractedFile.setFileSize(fileSize);
        extractedFile.setFilePath(targetPath.toAbsolutePath().toString());
        extractedFile.setFileStatus("ACTIVE");
        fileInfoMapper.insert(extractedFile);
        extractedFiles.add(extractedFile);
      }
    }

    return new BatchExtractResult(extractedFiles, skippedFiles);
  }

  private long copyZipEntry(ZipInputStream zipInputStream, Path targetPath) throws IOException {
    long currentSize = 0L;
    byte[] buffer = new byte[8192];
    try (var outputStream = Files.newOutputStream(targetPath)) {
      int len;
      while ((len = zipInputStream.read(buffer)) > 0) {
        currentSize += len;
        if (currentSize > maxFileSize) {
          throw new BusinessException(400, "压缩包内单个文件大小超出限制");
        }
        outputStream.write(buffer, 0, len);
      }
    }
    return currentSize;
  }

  private Set<String> parseAllowedTypes(String value) {
    Set<String> result = new HashSet<>();
    if (!StringUtils.hasText(value)) {
      return result;
    }
    for (String item : value.split(",")) {
      if (StringUtils.hasText(item)) {
        result.add(item.trim().toLowerCase(Locale.ROOT));
      }
    }
    return result;
  }

  private String resolveMimeType(String ext) {
    return switch (ext.toLowerCase(Locale.ROOT)) {
      case "pdf" -> "application/pdf";
      case "txt" -> "text/plain";
      case "png" -> "image/png";
      case "jpg", "jpeg" -> "image/jpeg";
      case "doc", "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
      case "xls", "xlsx" -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
      case "ofd" -> "application/octet-stream";
      default -> "application/octet-stream";
    };
  }

  private record BatchExtractResult(List<FileInfo> files, List<String> skippedFiles) {
  }
}
