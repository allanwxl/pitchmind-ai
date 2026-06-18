package com.football.platform.odds.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.football.platform.odds.domain.MatchOdds;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MatchOddsMapper extends BaseMapper<MatchOdds> {
}

