package com.fanny.ofd;

import com.fanny.ofd.entity.FileInfo;
import com.fanny.ofd.task.ConversionResult;
import com.fanny.ofd.task.MockDocumentConversionEngine;
import com.fanny.ofd.task.OfdrwDocumentConversionEngine;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import javax.imageio.ImageIO;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class OfdrwDocumentConversionEngineTests {

  @Test
  void shouldConvertWithRealOfdrwEngine() throws Exception {
    Path tempDir = Files.createTempDirectory("ofdrw-real-engine-");
    try {
      Path imagePath = createSampleImage(tempDir);
      Path pdfPath = createSamplePdf(tempDir);

      MockDocumentConversionEngine fallbackEngine = new MockDocumentConversionEngine(tempDir.toString());
      OfdrwDocumentConversionEngine engine = new OfdrwDocumentConversionEngine(tempDir.toString(), fallbackEngine);

      FileInfo imageFile = new FileInfo();
      imageFile.setOriginalFileName("sample.png");
      imageFile.setFileExt("png");
      imageFile.setFilePath(imagePath.toString());

      ConversionResult imageToOfd = engine.convert(imageFile, "ofd");
      assertTrue(Files.exists(Path.of(imageToOfd.getFilePath())));

      FileInfo generatedOfd = new FileInfo();
      generatedOfd.setOriginalFileName(imageToOfd.getOriginalFileName());
      generatedOfd.setFileExt("ofd");
      generatedOfd.setFilePath(imageToOfd.getFilePath());

      ConversionResult ofdToPdf = engine.convert(generatedOfd, "pdf");
      assertTrue(Files.exists(Path.of(ofdToPdf.getFilePath())));

      ConversionResult ofdToPng = engine.convert(generatedOfd, "png");
      assertTrue(Files.exists(Path.of(ofdToPng.getFilePath())));

      FileInfo pdfFile = new FileInfo();
      pdfFile.setOriginalFileName("sample.pdf");
      pdfFile.setFileExt("pdf");
      pdfFile.setFilePath(pdfPath.toString());

      ConversionResult pdfToOfd = engine.convert(pdfFile, "ofd");
      assertTrue(Files.exists(Path.of(pdfToOfd.getFilePath())));

      Path txtPath = tempDir.resolve("sample.txt");
      Files.writeString(txtPath, "第一行文本\n第二行文本\nOFD Converter", StandardCharsets.UTF_8);

      FileInfo txtFile = new FileInfo();
      txtFile.setOriginalFileName("sample.txt");
      txtFile.setFileExt("txt");
      txtFile.setFilePath(txtPath.toString());

      ConversionResult txtToOfd = engine.convert(txtFile, "ofd");
      assertTrue(Files.exists(Path.of(txtToOfd.getFilePath())));

      FileInfo txtGeneratedOfd = new FileInfo();
      txtGeneratedOfd.setOriginalFileName(txtToOfd.getOriginalFileName());
      txtGeneratedOfd.setFileExt("ofd");
      txtGeneratedOfd.setFilePath(txtToOfd.getFilePath());

      ConversionResult ofdToTxt = engine.convert(txtGeneratedOfd, "txt");
      assertTrue(Files.exists(Path.of(ofdToTxt.getFilePath())));
    } finally {
      deleteDirectory(tempDir);
    }
  }

  private Path createSampleImage(Path tempDir) throws IOException {
    Path imagePath = tempDir.resolve("sample.png");
    BufferedImage image = new BufferedImage(400, 200, BufferedImage.TYPE_INT_ARGB);
    Graphics2D graphics = image.createGraphics();
    try {
      graphics.setColor(Color.WHITE);
      graphics.fillRect(0, 0, 400, 200);
      graphics.setColor(new Color(37, 99, 235));
      graphics.fillRoundRect(40, 40, 320, 120, 24, 24);
      graphics.setColor(Color.BLACK);
      graphics.drawString("OFD Converter", 150, 105);
    } finally {
      graphics.dispose();
    }
    ImageIO.write(image, "png", imagePath.toFile());
    return imagePath;
  }

  private Path createSamplePdf(Path tempDir) throws IOException {
    Path pdfPath = tempDir.resolve("sample.pdf");
    try (PDDocument document = new PDDocument()) {
      PDPage page = new PDPage(PDRectangle.A4);
      document.addPage(page);
      try (PDPageContentStream stream = new PDPageContentStream(document, page)) {
        stream.beginText();
        stream.setFont(PDType1Font.HELVETICA, 18);
        stream.newLineAtOffset(80, 720);
        stream.showText("PDF To OFD Sample");
        stream.endText();
      }
      document.save(pdfPath.toFile());
    }
    return pdfPath;
  }

  private void deleteDirectory(Path dir) throws IOException {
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
    }
  }
}
