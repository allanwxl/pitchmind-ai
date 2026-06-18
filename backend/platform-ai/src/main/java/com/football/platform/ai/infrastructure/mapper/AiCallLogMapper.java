package com.football.platform.ai.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.football.platform.ai.domain.AiCallLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AiCallLogMapper extends BaseMapper<AiCallLog> {
}

