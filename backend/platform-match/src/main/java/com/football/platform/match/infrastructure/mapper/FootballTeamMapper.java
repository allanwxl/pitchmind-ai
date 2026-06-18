package com.football.platform.match.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.football.platform.match.domain.FootballTeam;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface FootballTeamMapper extends BaseMapper<FootballTeam> {
}
