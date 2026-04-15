package com.fanny.ofd.dto.record;

import lombok.Data;

@Data
public class RecordQueryDTO {

  private Integer pageNum = 1;
  private Integer pageSize = 10;
  private String sourceFormat;
  private String targetFormat;
  private String startTime;
  private String endTime;
}
