package com.fanny.ofd.service;

import com.fanny.ofd.dto.file.FileQueryDTO;
import com.fanny.ofd.vo.file.FileInfoVO;
import java.nio.file.Path;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;

public interface FileService {

  FileInfoVO upload(MultipartFile file);

  List<FileInfoVO> list(FileQueryDTO queryDTO);

  FileInfoVO getById(Long id);

  void delete(Long id);

  Path getDownloadPath(Long id);

  FileInfoVO getAuthorizedFileInfo(Long id);
}
