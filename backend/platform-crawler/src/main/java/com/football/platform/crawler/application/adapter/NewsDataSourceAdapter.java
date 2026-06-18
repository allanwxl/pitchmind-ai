package com.football.platform.crawler.application.adapter;

import com.football.platform.crawler.application.adapter.CrawlerDataRecord.FetchResult;
import com.football.platform.crawler.application.adapter.CrawlerDataRecord.NewsItem;

public interface NewsDataSourceAdapter {

    FetchResult<NewsItem> fetchNews(CrawlerQuery query);
}
