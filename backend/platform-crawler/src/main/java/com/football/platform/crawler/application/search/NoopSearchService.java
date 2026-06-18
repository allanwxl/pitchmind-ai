package com.football.platform.crawler.application.search;

import com.football.platform.crawler.application.adapter.CrawlerDataRecord.SearchResultItem;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class NoopSearchService implements CrawlerSearchService {

    @Override
    public String name() {
        return "noop";
    }

    @Override
    public List<SearchResultItem> search(String keyword, int limit) {
        return List.of();
    }
}
