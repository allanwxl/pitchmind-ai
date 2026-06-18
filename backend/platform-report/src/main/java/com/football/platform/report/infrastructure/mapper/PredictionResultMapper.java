package com.football.platform.report.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.football.platform.report.domain.PredictionResult;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PredictionResultMapper extends BaseMapper<PredictionResult> {
}
