package com.football.platform.crawler.application.adapter;

import com.football.platform.crawler.application.adapter.CrawlerDataRecord.FetchResult;
import com.football.platform.crawler.application.adapter.CrawlerDataRecord.OddsItem;

public interface OddsDataSourceAdapter {

    FetchResult<OddsItem> fetchOdds(CrawlerQuery query);
}
