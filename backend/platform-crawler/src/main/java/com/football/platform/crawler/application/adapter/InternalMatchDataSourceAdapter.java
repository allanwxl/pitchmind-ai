package com.football.platform.crawler.application.adapter;

import com.football.platform.crawler.application.adapter.CrawlerDataRecord.FetchResult;
import com.football.platform.crawler.application.adapter.CrawlerDataRecord.MatchItem;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class InternalMatchDataSourceAdapter implements MatchDataSourceAdapter {

    private static final DateTimeFormatter ISO = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    @Override
    public FetchResult<MatchItem> fetchMatches(CrawlerQuery query) {
        int daysAhead = query.getDaysAhead() == null ? 7 : Math.max(1, Math.min(query.getDaysAhead(), 30));
        String league = query.getLeagueName() == null || query.getLeagueName().isBlank()
                ? "Premier League"
                : query.getLeagueName();
        List<MatchItem> items = new ArrayList<>();
        LocalDateTime base = LocalDateTime.now().withMinute(0).withSecond(0).withNano(0);
        String[] pairs = new String[] {
                "Manchester City|Chelsea",
                "Arsenal|Tottenham Hotspur",
                "Liverpool|Manchester United",
                "Newcastle United|Aston Villa"
        };
        for (int i = 0; i < pairs.length; i++) {
            String[] teams = pairs[i].split("\\|");
            MatchItem item = new MatchItem();
            item.externalId = String.format("internal-match-%s-%d", league.replaceAll("\\s+", "-").toLowerCase(), i);
            item.leagueName = league;
            item.season = currentSeason();
            item.matchTime = base.plusDays(i + 1).withHour(15 + (i % 4));
            item.homeTeam = teams[0];
            item.awayTeam = teams[1];
            item.status = "scheduled";
            item.homeScore = null;
            item.awayScore = null;
            items.add(item);
            if (items.size() >= daysAhead) {
                break;
            }
        }
        return new FetchResult<>(items, "internal-fixture-sample");
    }

    private String currentSeason() {
        int year = LocalDateTime.now().getYear();
        int month = LocalDateTime.now().getMonthValue();
        if (month >= 7) {
            return year + "/" + (year + 1);
        }
        return (year - 1) + "/" + year;
    }
}
