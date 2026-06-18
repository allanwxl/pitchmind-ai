package com.football.platform.crawler.application.adapter;

import com.football.platform.crawler.application.adapter.CrawlerDataRecord.FetchResult;
import com.football.platform.crawler.application.adapter.CrawlerDataRecord.MatchItem;

public interface MatchDataSourceAdapter {

    FetchResult<MatchItem> fetchMatches(CrawlerQuery query);
}
