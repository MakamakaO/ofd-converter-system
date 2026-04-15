package com.fanny.ofd.vo.common;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PageResult<T> {

  private Long total;
  private Integer pageNum;
  private Integer pageSize;
  private List<T> list;
}
