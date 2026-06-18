package com.football.platform.crawler.application.adapter;

import com.football.platform.crawler.application.adapter.CrawlerDataRecord.FetchResult;
import com.football.platform.crawler.application.adapter.CrawlerDataRecord.NewsItem;
import com.football.platform.crawler.application.adapter.CrawlerDataRecord.SearchResultItem;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class InternalNewsDataSourceAdapter implements NewsDataSourceAdapter {

    @Override
    public FetchResult<NewsItem> fetchNews(CrawlerQuery query) {
        int limit = query.getLimit() == null ? 5 : Math.max(1, Math.min(query.getLimit(), 30));
        List<NewsItem> items = new java.util.ArrayList<>();
        for (int i = 0; i < limit; i++) {
            NewsItem item = new NewsItem();
            item.matchExternalId = query.getExternalMatchId();
            item.title = "内部示例新闻：球队近况与伤停更新 #" + (i + 1);
            item.url = "https://example.com/news/internal-" + (i + 1);
            item.source = "internal-news-sample";
            item.summary = "由内置数据源生成的新闻样例，用于阶段 D 联调。";
            item.sentiment = i % 2 == 0 ? "positive" : "negative";
            item.impactLevel = i == 0 ? "high" : "medium";
            item.keywords = "示例,内部数据,阶段D";
            item.publishedAt = LocalDateTime.now().minusHours(i);
            items.add(item);
        }
        return new FetchResult<>(items, "internal-news-sample");
    }

    public List<SearchResultItem> searchInternal(String keyword, int limit) {
        if (keyword == null || keyword.isBlank()) {
            return Collections.emptyList();
        }
        int size = Math.max(1, Math.min(limit, 5));
        List<SearchResultItem> results = new java.util.ArrayList<>();
        for (int i = 0; i < size; i++) {
            SearchResultItem item = new SearchResultItem();
            item.title = keyword + " 内部示例 #" + (i + 1);
            item.url = "https://example.com/news/internal-" + keyword.hashCode() + "-" + i;
            item.snippet = "这是一条由内置数据源返回的与「" + keyword + "」相关的样例新闻。";
            item.source = "internal-news-sample";
            results.add(item);
        }
        return results;
    }
}
