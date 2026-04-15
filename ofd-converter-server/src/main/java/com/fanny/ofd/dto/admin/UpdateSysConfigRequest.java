package com.fanny.ofd.dto.admin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateSysConfigRequest {

  @NotBlank(message = "配置值不能为空")
  private String configValue;

  private String remark;

  @NotNull(message = "启用状态不能为空")
  private Integer enabled;
}
