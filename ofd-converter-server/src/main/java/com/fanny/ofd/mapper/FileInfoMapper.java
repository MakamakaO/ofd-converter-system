package com.fanny.ofd.mapper;

import com.fanny.ofd.entity.FileInfo;
import com.fanny.ofd.vo.admin.AdminFileVO;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface FileInfoMapper {

  int insert(FileInfo fileInfo);

  FileInfo selectById(@Param("id") Long id);

  List<FileInfo> selectByCondition(@Param("userId") Long userId, @Param("isAdmin") boolean isAdmin, @Param("fileExt") String fileExt);

  int markDeletedById(@Param("id") Long id);

  Long countByAdminCondition(
    @Param("keyword") String keyword,
    @Param("fileExt") String fileExt,
    @Param("username") String username
  );

  List<AdminFileVO> selectByAdminCondition(
    @Param("keyword") String keyword,
    @Param("fileExt") String fileExt,
    @Param("username") String username,
    @Param("offset") Integer offset,
    @Param("pageSize") Integer pageSize
  );

  List<FileInfo> selectExpiredFiles(@Param("expireBefore") LocalDateTime expireBefore);
}
