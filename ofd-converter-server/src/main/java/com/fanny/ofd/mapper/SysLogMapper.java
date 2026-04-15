package com.fanny.ofd.mapper;

import com.fanny.ofd.entity.SysLog;
import com.fanny.ofd.vo.admin.SysLogStatsItemVO;
import com.fanny.ofd.vo.admin.SysLogVO;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface SysLogMapper {

  int insert(SysLog sysLog);

  Long countByCondition(
    @Param("module") String module,
    @Param("operation") String operation,
    @Param("status") String status,
    @Param("username") String username,
    @Param("startTime") LocalDateTime startTime,
    @Param("endTime") LocalDateTime endTime
  );

  List<SysLogVO> selectByCondition(
    @Param("module") String module,
    @Param("operation") String operation,
    @Param("status") String status,
    @Param("username") String username,
    @Param("startTime") LocalDateTime startTime,
    @Param("endTime") LocalDateTime endTime,
    @Param("offset") Integer offset,
    @Param("pageSize") Integer pageSize
  );

  Long countStats(
    @Param("operation") String operation,
    @Param("startTime") LocalDateTime startTime,
    @Param("endTime") LocalDateTime endTime
  );

  Long countStatsByStatus(
    @Param("operation") String operation,
    @Param("status") String status,
    @Param("startTime") LocalDateTime startTime,
    @Param("endTime") LocalDateTime endTime
  );

  List<SysLogStatsItemVO> selectStatsByOperation(
    @Param("operation") String operation,
    @Param("startTime") LocalDateTime startTime,
    @Param("endTime") LocalDateTime endTime
  );
}
