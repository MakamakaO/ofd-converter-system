package com.fanny.ofd.service;

import com.fanny.ofd.dto.record.RecordQueryDTO;
import com.fanny.ofd.vo.common.PageResult;
import com.fanny.ofd.vo.record.ConvertRecordVO;

public interface ConvertRecordService {

  PageResult<ConvertRecordVO> page(RecordQueryDTO queryDTO);

  ConvertRecordVO getById(Long id);

  void delete(Long id);
}
