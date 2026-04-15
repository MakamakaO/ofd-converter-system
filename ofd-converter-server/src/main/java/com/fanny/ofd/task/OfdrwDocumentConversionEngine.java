package com.fanny.ofd.task;

import com.fanny.ofd.common.exception.BusinessException;
import com.fanny.ofd.entity.FileInfo;
import com.fanny.ofd.util.FileTypeUtil;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import javax.imageio.ImageIO;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.ofdrw.font.FontName;
import org.ofdrw.converter.export.ImageExporter;
import org.ofdrw.converter.export.PDFExporterPDFBox;
import org.ofdrw.converter.ofdconverter.ImageConverter;
import org.ofdrw.converter.ofdconverter.PDFConverter;
import org.ofdrw.layout.OFDDoc;
import org.ofdrw.layout.PageLayout;
import org.ofdrw.layout.element.Paragraph;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Primary
@Component
@Profile("!test")
public class OfdrwDocumentConversionEngine implements DocumentConversionEngine {

  private static final Set<String> IMAGE_TYPES = Set.of("png", "jpg", "jpeg");

  private final Path outputDir;
  private final MockDocumentConversionEngine fallbackEngine;

  public OfdrwDocumentConversionEngine(
    @Value("${ofd.convert.output-dir}") String outputDir,
    MockDocumentConversionEngine fallbackEngine
  ) {
    this.outputDir = Paths.get(outputDir);
    this.fallbackEngine = fallbackEngine;
  }

  @Override
  public ConversionResult convert(FileInfo sourceFile, String targetFormat) {
    String sourceExt = normalizeExt(sourceFile.getFileExt());
    String normalizedTarget = normalizeTarget(targetFormat);
    Path sourcePath = resolveSourcePath(sourceFile);

    try {
      Files.createDirectories(outputDir);
      if ("ofd".equals(sourceExt) && "pdf".equals(normalizedTarget)) {
        return convertOfdToPdf(sourceFile, sourcePath);
      }
      if ("ofd".equals(sourceExt) && IMAGE_TYPES.contains(normalizedTarget)) {
        return convertOfdToImage(sourceFile, sourcePath, normalizedTarget);
      }
      if ("pdf".equals(sourceExt) && "ofd".equals(normalizedTarget)) {
        return convertPdfToOfd(sourceFile, sourcePath);
      }
      if (IMAGE_TYPES.contains(sourceExt) && "ofd".equals(normalizedTarget)) {
        return convertImageToOfd(sourceFile, sourcePath);
      }
      if ("txt".equals(sourceExt) && "ofd".equals(normalizedTarget)) {
        return convertTxtToOfd(sourceFile, sourcePath);
      }
      if ("ofd".equals(sourceExt) && "txt".equals(normalizedTarget)) {
        return convertOfdToTxt(sourceFile, sourcePath);
      }
      return fallbackEngine.convert(sourceFile, targetFormat);
    } catch (BusinessException e) {
      throw e;
    } catch (Exception e) {
      throw new BusinessException(500, buildConvertFailedMessage(sourceExt, normalizedTarget, e));
    }
  }

  private ConversionResult convertOfdToPdf(FileInfo sourceFile, Path sourcePath) throws IOException {
    String targetExt = "pdf";
    Path targetPath = createTargetPath(targetExt);
    try (PDFExporterPDFBox exporter = new PDFExporterPDFBox(sourcePath, targetPath)) {
      exporter.export();
    }
    return buildResult(sourceFile.getOriginalFileName(), targetPath, targetExt);
  }

  private ConversionResult convertOfdToImage(FileInfo sourceFile, Path sourcePath, String targetExt) throws IOException {
    String exportType = "jpg".equals(targetExt) ? "JPG" : "PNG";
    Path exportDir = outputDir.resolve(UUID.randomUUID().toString().replace("-", "")).normalize();
    List<Path> exportedImages = new ArrayList<>();
    try {
      Files.createDirectories(exportDir);
      try (ImageExporter exporter = new ImageExporter(sourcePath, exportDir, exportType, 15d)) {
        exporter.export();
        exportedImages = new ArrayList<>(exporter.getImgFilePaths());
      }
      if (exportedImages.isEmpty()) {
        throw new BusinessException(500, "OFD导出图片失败，未生成任何页面图片");
      }
      Path mergedTargetPath = createTargetPath(targetExt);
      mergeImages(exportedImages, mergedTargetPath, targetExt);
      return buildResult(sourceFile.getOriginalFileName(), mergedTargetPath, targetExt);
    } finally {
      deleteDirectoryQuietly(exportDir);
    }
  }

  private ConversionResult convertPdfToOfd(FileInfo sourceFile, Path sourcePath) throws IOException {
    String targetExt = "ofd";
    Path targetPath = createTargetPath(targetExt);
    try (PDFConverter converter = new PDFConverter(targetPath)) {
      converter.convert(sourcePath);
    }
    return buildResult(sourceFile.getOriginalFileName(), targetPath, targetExt);
  }

  private ConversionResult convertImageToOfd(FileInfo sourceFile, Path sourcePath) throws IOException {
    String targetExt = "ofd";
    Path targetPath = createTargetPath(targetExt);
    try (ImageConverter converter = new ImageConverter(targetPath)) {
      converter.convert(sourcePath);
    }
    return buildResult(sourceFile.getOriginalFileName(), targetPath, targetExt);
  }

  private ConversionResult convertTxtToOfd(FileInfo sourceFile, Path sourcePath) throws IOException {
    String targetExt = "ofd";
    Path targetPath = createTargetPath(targetExt);
    List<String> lines = Files.readAllLines(sourcePath, StandardCharsets.UTF_8);

    try (OFDDoc ofdDoc = new OFDDoc(targetPath)) {
      ofdDoc.setDefaultPageLayout(PageLayout.A4().setMargin(20d, 18d, 20d, 18d));
      if (lines.isEmpty()) {
        ofdDoc.add(new Paragraph(" ").setFontSize(12d).setDefaultFont(FontName.SimSun.font()));
      } else {
        for (String line : lines) {
          String content = line == null || line.isBlank() ? " " : line;
          ofdDoc.add(
            new Paragraph(content)
              .setFontSize(12d)
              .setLineSpace(4d)
              .setFirstLineIndent(0)
              .setDefaultFont(FontName.SimSun.font())
          );
        }
      }
    }
    return buildResult(sourceFile.getOriginalFileName(), targetPath, targetExt);
  }

  private ConversionResult convertOfdToTxt(FileInfo sourceFile, Path sourcePath) throws IOException {
    Path tempPdfPath = createTargetPath("pdf");
    Path targetPath = createTargetPath("txt");
    try (PDFExporterPDFBox exporter = new PDFExporterPDFBox(sourcePath, tempPdfPath)) {
      exporter.export();
    }

    String textContent;
    try (PDDocument document = PDDocument.load(tempPdfPath.toFile())) {
      PDFTextStripper stripper = new PDFTextStripper();
      textContent = stripper.getText(document);
    } finally {
      Files.deleteIfExists(tempPdfPath);
    }

    try (BufferedWriter writer = Files.newBufferedWriter(targetPath, StandardCharsets.UTF_8)) {
      writer.write(textContent == null ? "" : textContent.stripTrailing());
    }
    return buildResult(sourceFile.getOriginalFileName(), targetPath, "txt");
  }

  private void mergeImages(List<Path> imagePaths, Path targetPath, String targetExt) throws IOException {
    List<BufferedImage> images = new ArrayList<>();
    for (Path imagePath : imagePaths) {
      BufferedImage image = ImageIO.read(imagePath.toFile());
      if (image == null) {
        throw new BusinessException(500, "读取导出的页面图片失败：" + imagePath.getFileName());
      }
      images.add(image);
    }

    int totalWidth = images.stream().mapToInt(BufferedImage::getWidth).max().orElse(0);
    int totalHeight = images.stream().mapToInt(BufferedImage::getHeight).sum();
    int imageType = "jpg".equals(targetExt) ? BufferedImage.TYPE_INT_RGB : BufferedImage.TYPE_INT_ARGB;
    BufferedImage merged = new BufferedImage(totalWidth, totalHeight, imageType);
    Graphics2D graphics = merged.createGraphics();
    try {
      if ("jpg".equals(targetExt)) {
        graphics.setColor(Color.WHITE);
        graphics.fillRect(0, 0, totalWidth, totalHeight);
      }
      int y = 0;
      for (BufferedImage image : images) {
        int x = Math.max(0, (totalWidth - image.getWidth()) / 2);
        graphics.drawImage(image, x, y, null);
        y += image.getHeight();
      }
    } finally {
      graphics.dispose();
    }
    if (!ImageIO.write(merged, "jpg".equals(targetExt) ? "jpg" : "png", targetPath.toFile())) {
      throw new BusinessException(500, "写入合成图片失败");
    }
  }

  private ConversionResult buildResult(String sourceFileName, Path targetPath, String targetExt) throws IOException {
    String originalFileName = buildTargetFileName(sourceFileName, targetExt);
    return ConversionResult.builder()
      .originalFileName(originalFileName)
      .storedFileName(targetPath.getFileName().toString())
      .fileExt(targetExt)
      .mimeType(resolveMimeType(targetExt))
      .fileSize(Files.size(targetPath))
      .filePath(targetPath.toAbsolutePath().toString())
      .build();
  }

  private Path createTargetPath(String targetExt) {
    String storedFileName = UUID.randomUUID().toString().replace("-", "") + "." + targetExt;
    return outputDir.resolve(storedFileName).normalize();
  }

  private Path resolveSourcePath(FileInfo sourceFile) {
    if (!StringUtils.hasText(sourceFile.getFilePath())) {
      throw new BusinessException(400, "源文件路径不存在");
    }
    Path sourcePath = Paths.get(sourceFile.getFilePath()).normalize();
    if (!Files.exists(sourcePath)) {
      throw new BusinessException(404, "源文件不存在或已被删除");
    }
    return sourcePath;
  }

  private String normalizeExt(String ext) {
    return ext == null ? "" : ext.trim().toLowerCase(Locale.ROOT);
  }

  private String normalizeTarget(String targetFormat) {
    String normalized = targetFormat == null ? "" : targetFormat.trim().toLowerCase(Locale.ROOT);
    return switch (normalized) {
      case "jpeg" -> "jpg";
      case "doc", "docx", "word" -> "word";
      case "xls", "xlsx", "excel" -> "excel";
      default -> normalized;
    };
  }

  private String buildTargetFileName(String sourceFileName, String targetExt) {
    String baseName = sourceFileName;
    if (StringUtils.hasText(sourceFileName) && sourceFileName.contains(".")) {
      baseName = sourceFileName.substring(0, sourceFileName.lastIndexOf('.'));
    }
    return baseName + "_converted." + targetExt;
  }

  private String resolveMimeType(String ext) {
    return switch (ext.toLowerCase(Locale.ROOT)) {
      case "pdf" -> "application/pdf";
      case "png" -> "image/png";
      case "jpg", "jpeg" -> "image/jpeg";
      case "txt" -> "text/plain";
      case "ofd" -> "application/octet-stream";
      default -> "application/octet-stream";
    };
  }

  private String buildConvertFailedMessage(String sourceExt, String targetExt, Exception e) {
    String reason = e.getMessage();
    if (!StringUtils.hasText(reason)) {
      reason = e.getClass().getSimpleName();
    }
    return "真实转换失败（" + sourceExt + " -> " + targetExt + "）：" + reason;
  }

  private void deleteDirectoryQuietly(Path dir) {
    if (dir == null || !Files.exists(dir)) {
      return;
    }
    try (var stream = Files.walk(dir)) {
      stream.sorted(Comparator.reverseOrder()).forEach(path -> {
        try {
          Files.deleteIfExists(path);
        } catch (IOException ignored) {
        }
      });
    } catch (IOException ignored) {
    }
  }
}
