package com.fanny.ofd.controller;

import com.fanny.ofd.common.result.Result;
import com.fanny.ofd.dto.file.FileQueryDTO;
import com.fanny.ofd.service.FileService;
import com.fanny.ofd.vo.file.FileInfoVO;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/files")
public class FileController {

  private final FileService fileService;

  public FileController(FileService fileService) {
    this.fileService = fileService;
  }

  @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public Result<FileInfoVO> upload(@RequestPart("file") MultipartFile file) {
    return Result.success("上传成功", fileService.upload(file));
  }

  @GetMapping
  public Result<List<FileInfoVO>> list(@ModelAttribute FileQueryDTO queryDTO) {
    return Result.success(fileService.list(queryDTO));
  }

  @GetMapping("/{id}")
  public Result<FileInfoVO> getById(@PathVariable Long id) {
    return Result.success(fileService.getById(id));
  }

  @DeleteMapping("/{id}")
  public Result<Void> delete(@PathVariable Long id) {
    fileService.delete(id);
    return Result.success("删除成功", null);
  }

  @GetMapping("/download/{id}")
  public ResponseEntity<Resource> download(@PathVariable Long id) throws IOException {
    FileInfoVO fileInfo = fileService.getAuthorizedFileInfo(id);
    Path path = fileService.getDownloadPath(id);
    Resource resource = new InputStreamResource(Files.newInputStream(path));
    String fileName = URLEncoder.encode(fileInfo.getOriginalFileName(), StandardCharsets.UTF_8);

    return ResponseEntity.ok()
      .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + fileName)
      .contentType(MediaType.parseMediaType(fileInfo.getMimeType()))
      .contentLength(Files.size(path))
      .body(resource);
  }
}
