package com.football.platform.match.interfaces.dto;

import java.time.LocalDate;

public record MatchQuery(
        Long page,
        Long pageSize,
        LocalDate date,
        Long teamId,
        String leagueName,
        String status
) {

    public long normalizedPage() {
        return page == null || page < 1 ? 1 : page;
    }

    public long normalizedPageSize() {
        if (pageSize == null || pageSize < 1) {
            return 20;
        }
        return Math.min(pageSize, 100);
    }
}
