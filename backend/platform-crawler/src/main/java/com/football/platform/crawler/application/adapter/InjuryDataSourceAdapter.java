package com.football.platform.crawler.application.adapter;

import com.football.platform.crawler.application.adapter.CrawlerDataRecord.FetchResult;
import com.football.platform.crawler.application.adapter.CrawlerDataRecord.InjuryItem;

public interface InjuryDataSourceAdapter {

    FetchResult<InjuryItem> fetchInjuries(CrawlerQuery query);
}
