package com.fanny.ofd.mapper;

import com.fanny.ofd.entity.ConvertRecord;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ConvertRecordMapper {

  int insert(ConvertRecord record);

  int updateByTaskId(ConvertRecord record);

  ConvertRecord selectById(@Param("id") Long id);

  ConvertRecord selectByTaskId(@Param("taskId") Long taskId);

  Long countByCondition(
    @Param("userId") Long userId,
    @Param("isAdmin") boolean isAdmin,
    @Param("sourceFormat") String sourceFormat,
    @Param("targetFormat") String targetFormat,
    @Param("startTime") LocalDateTime startTime,
    @Param("endTime") LocalDateTime endTime
  );

  List<ConvertRecord> selectByCondition(
    @Param("userId") Long userId,
    @Param("isAdmin") boolean isAdmin,
    @Param("sourceFormat") String sourceFormat,
    @Param("targetFormat") String targetFormat,
    @Param("startTime") LocalDateTime startTime,
    @Param("endTime") LocalDateTime endTime,
    @Param("offset") Integer offset,
    @Param("pageSize") Integer pageSize
  );

  int markDeletedById(@Param("id") Long id);

  List<ConvertRecord> selectExpiredRecords(@Param("expireBefore") LocalDateTime expireBefore);
}
