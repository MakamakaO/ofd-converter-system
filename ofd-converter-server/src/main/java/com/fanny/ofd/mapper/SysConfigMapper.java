package com.fanny.ofd.mapper;

import com.fanny.ofd.entity.SysConfig;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface SysConfigMapper {

  SysConfig selectById(@Param("id") Long id);

  SysConfig selectByKey(@Param("configKey") String configKey);

  Long countByCondition(@Param("keyword") String keyword);

  List<SysConfig> selectByCondition(
    @Param("keyword") String keyword,
    @Param("offset") Integer offset,
    @Param("pageSize") Integer pageSize
  );

  int updateById(SysConfig sysConfig);
}
