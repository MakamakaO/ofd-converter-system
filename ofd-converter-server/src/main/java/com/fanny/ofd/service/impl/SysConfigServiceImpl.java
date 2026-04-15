package com.fanny.ofd.service.impl;

import com.fanny.ofd.common.exception.BusinessException;
import com.fanny.ofd.dto.admin.SysConfigQueryDTO;
import com.fanny.ofd.dto.admin.UpdateSysConfigRequest;
import com.fanny.ofd.entity.SysConfig;
import com.fanny.ofd.mapper.SysConfigMapper;
import com.fanny.ofd.service.SysConfigService;
import com.fanny.ofd.vo.admin.SysConfigVO;
import com.fanny.ofd.vo.common.PageResult;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class SysConfigServiceImpl implements SysConfigService {

  private final SysConfigMapper sysConfigMapper;

  public SysConfigServiceImpl(SysConfigMapper sysConfigMapper) {
    this.sysConfigMapper = sysConfigMapper;
  }

  @Override
  public PageResult<SysConfigVO> page(SysConfigQueryDTO queryDTO) {
    int pageNum = normalizePageNum(queryDTO.getPageNum());
    int pageSize = normalizePageSize(queryDTO.getPageSize());
    String keyword = StringUtils.hasText(queryDTO.getKeyword()) ? queryDTO.getKeyword().trim() : null;

    long total = sysConfigMapper.countByCondition(keyword);
    List<SysConfigVO> list = sysConfigMapper.selectByCondition(keyword, (pageNum - 1) * pageSize, pageSize)
      .stream().map(this::toVO).toList();
    return new PageResult<>(total, pageNum, pageSize, list);
  }

  @Override
  @Transactional(rollbackFor = Exception.class)
  public void update(Long id, UpdateSysConfigRequest request) {
    SysConfig sysConfig = sysConfigMapper.selectById(id);
    if (sysConfig == null) {
      throw new BusinessException(404, "系统配置不存在");
    }
    sysConfig.setConfigValue(request.getConfigValue().trim());
    sysConfig.setRemark(request.getRemark());
    sysConfig.setEnabled(request.getEnabled());
    if (sysConfigMapper.updateById(sysConfig) <= 0) {
      throw new BusinessException(500, "更新系统配置失败");
    }
  }

  @Override
  public String getEnabledConfigValue(String configKey) {
    if (!StringUtils.hasText(configKey)) {
      return null;
    }
    SysConfig sysConfig = sysConfigMapper.selectByKey(configKey.trim());
    if (sysConfig == null || !Integer.valueOf(1).equals(sysConfig.getEnabled())) {
      return null;
    }
    return StringUtils.hasText(sysConfig.getConfigValue()) ? sysConfig.getConfigValue().trim() : null;
  }

  private SysConfigVO toVO(SysConfig sysConfig) {
    return SysConfigVO.builder()
      .id(sysConfig.getId())
      .configKey(sysConfig.getConfigKey())
      .configName(sysConfig.getConfigName())
      .configValue(sysConfig.getConfigValue())
      .configType(sysConfig.getConfigType())
      .remark(sysConfig.getRemark())
      .enabled(sysConfig.getEnabled())
      .createTime(sysConfig.getCreateTime())
      .updateTime(sysConfig.getUpdateTime())
      .build();
  }

  private int normalizePageNum(Integer pageNum) {
    return pageNum == null || pageNum < 1 ? 1 : pageNum;
  }

  private int normalizePageSize(Integer pageSize) {
    return pageSize == null || pageSize < 1 ? 10 : Math.min(pageSize, 100);
  }
}
