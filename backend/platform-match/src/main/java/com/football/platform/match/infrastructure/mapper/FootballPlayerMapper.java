package com.football.platform.match.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.football.platform.match.domain.FootballPlayer;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface FootballPlayerMapper extends BaseMapper<FootballPlayer> {
}
