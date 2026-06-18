package com.football.platform.crawler.application.adapter;

import com.football.platform.crawler.application.adapter.CrawlerDataRecord.FetchResult;
import com.football.platform.crawler.application.adapter.CrawlerDataRecord.InjuryItem;
import com.football.platform.crawler.application.adapter.CrawlerDataRecord.MatchItem;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class InternalInjuryDataSourceAdapter implements InjuryDataSourceAdapter {

    @Override
    public FetchResult<InjuryItem> fetchInjuries(CrawlerQuery query) {
        if (query.getExternalMatchId() == null) {
            return new FetchResult<>(Collections.emptyList(), "internal-injury-sample");
        }
        InjuryItem item = new InjuryItem();
        item.matchExternalId = query.getExternalMatchId();
        item.teamName = "示例球队";
        item.playerName = "球员 A";
        item.reason = "肌肉疲劳";
        item.impactLevel = "medium";
        item.expectedReturnAt = LocalDateTime.now().plusDays(5);
        item.status = "doubtful";
        item.source = "internal-injury-sample";
        return new FetchResult<>(Collections.singletonList(item), "internal-injury-sample");
    }
}
