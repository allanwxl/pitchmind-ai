package com.football.platform.auth.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.football.platform.auth.domain.AppMembership;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AppMembershipMapper extends BaseMapper<AppMembership> {
}