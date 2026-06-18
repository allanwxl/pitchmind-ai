package com.football.platform.auth.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import com.football.platform.common.mybatis.BaseEntity;

@TableName("app_user_favorite")
public class AppUserFavorite extends BaseEntity {

    private Long userId;
    private Long matchId;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getMatchId() {
        return matchId;
    }

    public void setMatchId(Long matchId) {
        this.matchId = matchId;
    }
}