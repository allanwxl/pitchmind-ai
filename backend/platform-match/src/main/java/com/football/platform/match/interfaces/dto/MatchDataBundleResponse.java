package com.football.platform.match.interfaces.dto;

import java.util.List;

public record MatchDataBundleResponse(
        TeamResponse homeTeam,
        TeamResponse awayTeam,
        List<NewsResponse> news,
        List<InjuryResponse> injuries,
        List<HeadToHeadResponse> headToHead,
        List<RecentFormResponse> homeRecentForms,
        List<RecentFormResponse> awayRecentForms
) {
}
