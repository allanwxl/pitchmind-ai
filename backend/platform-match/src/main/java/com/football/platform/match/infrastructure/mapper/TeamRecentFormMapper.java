package com.football.platform.match.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.football.platform.match.domain.TeamRecentForm;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TeamRecentFormMapper extends BaseMapper<TeamRecentForm> {
}
