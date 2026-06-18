package com.football.platform.crawler.application.adapter;

import com.football.platform.crawler.application.adapter.CrawlerDataRecord.FetchResult;
import com.football.platform.crawler.application.adapter.CrawlerDataRecord.OddsItem;
import com.football.platform.odds.domain.OddsType;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class InternalOddsDataSourceAdapter implements OddsDataSourceAdapter {

    @Override
    public FetchResult<OddsItem> fetchOdds(CrawlerQuery query) {
        int limit = query.getLimit() == null ? 4 : Math.max(1, Math.min(query.getLimit(), 50));
        long base = 1000L;
        List<OddsItem> items = new ArrayList<>();
        for (int i = 0; i < limit; i++) {
            long matchExternalId = base + i;
            LocalDateTime collectTime = LocalDateTime.now();
            items.add(buildWinDrawWin(matchExternalId, collectTime));
            items.add(buildHandicap(matchExternalId, collectTime));
            items.add(buildOverUnder(matchExternalId, collectTime));
        }
        return new FetchResult<>(items, "internal-odds-sample");
    }

    private OddsItem buildWinDrawWin(long matchExternalId, LocalDateTime collectTime) {
        OddsItem item = new OddsItem();
        item.matchExternalId = matchExternalId;
        item.oddsType = OddsType.WIN_DRAW_WIN;
        item.marketName = "胜平负";
        item.homeWin = new BigDecimal("2.10");
        item.draw = new BigDecimal("3.20");
        item.awayWin = new BigDecimal("3.40");
        item.source = "internal-odds-sample";
        item.changeDirection = "stable";
        item.collectTime = collectTime;
        return item;
    }

    private OddsItem buildHandicap(long matchExternalId, LocalDateTime collectTime) {
        OddsItem item = new OddsItem();
        item.matchExternalId = matchExternalId;
        item.oddsType = OddsType.HANDICAP;
        item.marketName = "亚洲让球";
        item.handicap = new BigDecimal("0.50");
        item.homeLine = new BigDecimal("1.95");
        item.awayLine = new BigDecimal("1.95");
        item.source = "internal-odds-sample";
        item.changeDirection = "stable";
        item.collectTime = collectTime;
        return item;
    }

    private OddsItem buildOverUnder(long matchExternalId, LocalDateTime collectTime) {
        OddsItem item = new OddsItem();
        item.matchExternalId = matchExternalId;
        item.oddsType = OddsType.OVER_UNDER;
        item.marketName = "大小球";
        item.overUnderLine = new BigDecimal("2.50");
        item.overOdds = new BigDecimal("1.90");
        item.underOdds = new BigDecimal("1.95");
        item.source = "internal-odds-sample";
        item.changeDirection = "stable";
        item.collectTime = collectTime;
        return item;
    }
}
