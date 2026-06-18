package com.football.platform.crawler.application.search;

import com.football.platform.crawler.application.adapter.CrawlerDataRecord.SearchResultItem;
import java.util.List;

public interface CrawlerSearchService {

    String name();

    List<SearchResultItem> search(String keyword, int limit);
}
