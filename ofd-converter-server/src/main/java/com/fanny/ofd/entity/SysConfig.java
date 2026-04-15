package com.fanny.ofd.entity;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class SysConfig {

  private Long id;
  private String configKey;
  private String configName;
  private String configValue;
  private String configType;
  private String remark;
  private Integer enabled;
  private LocalDateTime createTime;
  private LocalDateTime updateTime;
}
