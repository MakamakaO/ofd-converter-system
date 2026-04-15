package com.fanny.ofd.task;

import com.fanny.ofd.common.exception.BusinessException;
import com.fanny.ofd.entity.FileInfo;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class MockDocumentConversionEngine implements DocumentConversionEngine {

  private final Path outputDir;

  public MockDocumentConversionEngine(@Value("${ofd.convert.output-dir}") String outputDir) {
    this.outputDir = Paths.get(outputDir);
  }

  @Override
  public ConversionResult convert(FileInfo sourceFile, String targetFormat) {
    validateSupport(sourceFile.getFileExt(), targetFormat);

    String sourceName = sourceFile.getOriginalFileName();
    String baseName = sourceName.contains(".")
      ? sourceName.substring(0, sourceName.lastIndexOf('.'))
      : sourceName;
    String storedFileName = UUID.randomUUID().toString().replace("-", "") + "." + targetFormat;
    String originalFileName = baseName + "_converted." + targetFormat;
    Path targetPath = outputDir.resolve(storedFileName).normalize();

    try {
      Files.createDirectories(outputDir);
      String content = """
        模拟转换结果文件
        sourceFile=%s
        sourceFormat=%s
        targetFormat=%s
        """.formatted(sourceFile.getOriginalFileName(), sourceFile.getFileExt(), targetFormat);
      Files.writeString(targetPath, content, StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new BusinessException(500, "生成模拟转换结果失败");
    }

    try {
      return ConversionResult.builder()
        .originalFileName(originalFileName)
        .storedFileName(storedFileName)
        .fileExt(targetFormat)
        .mimeType(resolveMimeType(targetFormat))
        .fileSize(Files.size(targetPath))
        .filePath(targetPath.toAbsolutePath().toString())
        .build();
    } catch (IOException e) {
      throw new BusinessException(500, "读取转换结果失败");
    }
  }

  private void validateSupport(String sourceExt, String targetFormat) {
    String sourceType = normalizeSourceType(sourceExt);
    String targetType = normalizeTargetType(targetFormat);

    boolean supported = switch (sourceType) {
      case "ofd" -> Set.of("txt", "pdf", "word", "excel", "png", "jpg").contains(targetType);
      case "pdf" -> "ofd".equals(targetType);
      case "word" -> "ofd".equals(targetType);
      case "excel" -> "ofd".equals(targetType);
      case "image" -> "ofd".equals(targetType);
      case "txt" -> "ofd".equals(targetType);
      default -> false;
    };

    if (!supported) {
      throw new BusinessException(400, "当前阶段不支持该转换关系：" + sourceExt + " -> " + targetFormat);
    }
  }

  private String normalizeSourceType(String ext) {
    String lower = ext.toLowerCase(Locale.ROOT);
    if ("ofd".equals(lower) || "pdf".equals(lower) || "txt".equals(lower)) {
      return lower;
    }
    if (Set.of("doc", "docx").contains(lower)) {
      return "word";
    }
    if (Set.of("xls", "xlsx").contains(lower)) {
      return "excel";
    }
    if (Set.of("png", "jpg", "jpeg").contains(lower)) {
      return "image";
    }
    return lower;
  }

  private String normalizeTargetType(String targetFormat) {
    String lower = targetFormat.toLowerCase(Locale.ROOT);
    return switch (lower) {
      case "doc", "docx", "word" -> "word";
      case "xls", "xlsx", "excel" -> "excel";
      case "jpeg", "jpg" -> "jpg";
      default -> lower;
    };
  }

  private String resolveMimeType(String ext) {
    return switch (ext.toLowerCase(Locale.ROOT)) {
      case "pdf" -> "application/pdf";
      case "txt" -> "text/plain";
      case "doc", "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
      case "xls", "xlsx" -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
      case "png" -> "image/png";
      case "jpg", "jpeg" -> "image/jpeg";
      case "ofd" -> "application/octet-stream";
      default -> "application/octet-stream";
    };
  }
}
