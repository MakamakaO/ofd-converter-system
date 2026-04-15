package com.fanny.ofd.vo.admin;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SysConfigVO {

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
