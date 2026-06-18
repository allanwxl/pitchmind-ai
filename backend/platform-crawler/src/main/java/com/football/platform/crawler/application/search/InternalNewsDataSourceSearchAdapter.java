package com.football.platform.crawler.application.search;

import com.football.platform.crawler.application.adapter.CrawlerDataRecord.SearchResultItem;
import com.football.platform.crawler.application.adapter.InternalNewsDataSourceAdapter;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class InternalNewsDataSourceSearchAdapter {

    private final InternalNewsDataSourceAdapter internalNewsDataSourceAdapter;

    public InternalNewsDataSourceSearchAdapter(InternalNewsDataSourceAdapter internalNewsDataSourceAdapter) {
        this.internalNewsDataSourceAdapter = internalNewsDataSourceAdapter;
    }

    public List<SearchResultItem> search(String keyword, int limit) {
        return internalNewsDataSourceAdapter.searchInternal(keyword, limit);
    }
}
