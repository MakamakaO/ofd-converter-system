package com.fanny.ofd.util;

import java.util.Locale;
import java.util.Set;
import org.springframework.util.StringUtils;

public final class FileTypeUtil {

  private FileTypeUtil() {
  }

  public static String getExtension(String fileName) {
    if (!StringUtils.hasText(fileName) || !fileName.contains(".")) {
      return "";
    }
    return fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
  }

  public static boolean isAllowed(String ext, Set<String> allowedTypes) {
    return StringUtils.hasText(ext) && allowedTypes.contains(ext.toLowerCase(Locale.ROOT));
  }
}
