package com.football.platform.system.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.football.platform.system.domain.ExternalDataSource;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ExternalDataSourceMapper extends BaseMapper<ExternalDataSource> {
}
