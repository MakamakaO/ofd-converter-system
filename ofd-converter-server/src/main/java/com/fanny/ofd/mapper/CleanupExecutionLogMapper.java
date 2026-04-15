package com.fanny.ofd.mapper;

import com.fanny.ofd.entity.CleanupExecutionLog;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface CleanupExecutionLogMapper {

  int insert(CleanupExecutionLog cleanupExecutionLog);

  Long countByCondition(
    @Param("triggerType") String triggerType,
    @Param("status") String status,
    @Param("startTime") LocalDateTime startTime,
    @Param("endTime") LocalDateTime endTime
  );

  List<CleanupExecutionLog> selectByCondition(
    @Param("triggerType") String triggerType,
    @Param("status") String status,
    @Param("startTime") LocalDateTime startTime,
    @Param("endTime") LocalDateTime endTime,
    @Param("offset") Integer offset,
    @Param("pageSize") Integer pageSize
  );
}
