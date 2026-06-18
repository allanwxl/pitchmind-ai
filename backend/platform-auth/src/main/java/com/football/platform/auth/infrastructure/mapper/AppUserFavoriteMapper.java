package com.football.platform.auth.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.football.platform.auth.domain.AppUserFavorite;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AppUserFavoriteMapper extends BaseMapper<AppUserFavorite> {
}