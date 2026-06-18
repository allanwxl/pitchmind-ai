package com.football.platform.crawler.application.adapter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class CrawlerDataRecord {

    public static class MatchItem {
        public String externalId;
        public String leagueName;
        public String season;
        public LocalDateTime matchTime;
        public String homeTeam;
        public String awayTeam;
        public String status;
        public Integer homeScore;
        public Integer awayScore;
    }

    public static class OddsItem {
        public Long matchExternalId;
        public String oddsType;
        public String marketName;
        public BigDecimal homeWin;
        public BigDecimal draw;
        public BigDecimal awayWin;
        public BigDecimal homeLine;
        public BigDecimal awayLine;
        public BigDecimal handicap;
        public BigDecimal overUnderLine;
        public BigDecimal overOdds;
        public BigDecimal underOdds;
        public String source;
        public String changeDirection;
        public LocalDateTime collectTime;
    }

    public static class NewsItem {
        public Long matchExternalId;
        public String title;
        public String url;
        public String source;
        public String summary;
        public String sentiment;
        public String impactLevel;
        public String keywords;
        public LocalDateTime publishedAt;
    }

    public static class InjuryItem {
        public Long matchExternalId;
        public String teamName;
        public String playerName;
        public String reason;
        public String impactLevel;
        public LocalDateTime expectedReturnAt;
        public String status;
        public String source;
    }

    public static class SearchResultItem {
        public String title;
        public String url;
        public String snippet;
        public String source;
    }

    public static class FetchResult<T> {
        public final List<T> items;
        public final String source;

        public FetchResult(List<T> items, String source) {
            this.items = items;
            this.source = source;
        }
    }
}
