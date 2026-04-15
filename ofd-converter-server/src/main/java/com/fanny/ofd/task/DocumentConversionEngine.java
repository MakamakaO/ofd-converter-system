package com.fanny.ofd.task;

import com.fanny.ofd.entity.FileInfo;

public interface DocumentConversionEngine {

  ConversionResult convert(FileInfo sourceFile, String targetFormat);
}
