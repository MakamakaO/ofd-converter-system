package com.fanny.ofd.mapper;

import com.fanny.ofd.entity.ConvertTask;
import com.fanny.ofd.vo.admin.AdminTaskVO;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ConvertTaskMapper {

  int insert(ConvertTask task);

  ConvertTask selectById(@Param("id") Long id);

  List<ConvertTask> selectByCondition(
    @Param("userId") Long userId,
    @Param("isAdmin") boolean isAdmin,
    @Param("taskStatus") String taskStatus,
    @Param("targetFormat") String targetFormat
  );

  int updateToProcessing(@Param("id") Long id, @Param("startTime") LocalDateTime startTime);

  int updateToSuccess(
    @Param("id") Long id,
    @Param("resultFileId") Long resultFileId,
    @Param("resultFilePath") String resultFilePath,
    @Param("finishTime") LocalDateTime finishTime,
    @Param("durationMs") Long durationMs
  );

  int updateToFailed(
    @Param("id") Long id,
    @Param("failReason") String failReason,
    @Param("finishTime") LocalDateTime finishTime,
    @Param("durationMs") Long durationMs
  );

  int markDeletedById(@Param("id") Long id);

  Long countByAdminCondition(
    @Param("taskStatus") String taskStatus,
    @Param("sourceFormat") String sourceFormat,
    @Param("targetFormat") String targetFormat,
    @Param("username") String username,
    @Param("taskNo") String taskNo
  );

  List<AdminTaskVO> selectByAdminCondition(
    @Param("taskStatus") String taskStatus,
    @Param("sourceFormat") String sourceFormat,
    @Param("targetFormat") String targetFormat,
    @Param("username") String username,
    @Param("taskNo") String taskNo,
    @Param("offset") Integer offset,
    @Param("pageSize") Integer pageSize
  );
}
