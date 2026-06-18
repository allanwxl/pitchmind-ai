package com.football.platform.crawler.application.adapter;

import com.football.platform.crawler.application.adapter.CrawlerDataRecord.FetchResult;
import com.football.platform.crawler.application.adapter.CrawlerDataRecord.InjuryItem;
import com.football.platform.crawler.application.adapter.CrawlerDataRecord.MatchItem;
import com.football.platform.crawler.application.adapter.CrawlerDataRecord.NewsItem;
import com.football.platform.crawler.application.adapter.CrawlerDataRecord.OddsItem;
import com.football.platform.crawler.application.adapter.CrawlerDataRecord.SearchResultItem;
import com.football.platform.crawler.domain.CrawlerDataSourceType;
import com.football.platform.system.domain.ExternalDataSource;
import com.football.platform.system.infrastructure.mapper.ExternalDataSourceMapper;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class CrawlerDataSourceFactory {

    private final InternalMatchDataSourceAdapter internalMatchAdapter;
    private final InternalOddsDataSourceAdapter internalOddsAdapter;
    private final InternalNewsDataSourceAdapter internalNewsAdapter;
    private final InternalInjuryDataSourceAdapter internalInjuryAdapter;
    private final HttpJsonDataSourceAdapter httpAdapter;
    private final ExternalDataSourceMapper externalDataSourceMapper;

    public CrawlerDataSourceFactory(
            InternalMatchDataSourceAdapter internalMatchAdapter,
            InternalOddsDataSourceAdapter internalOddsAdapter,
            InternalNewsDataSourceAdapter internalNewsAdapter,
            InternalInjuryDataSourceAdapter internalInjuryAdapter,
            HttpJsonDataSourceAdapter httpAdapter,
            ExternalDataSourceMapper externalDataSourceMapper
    ) {
        this.internalMatchAdapter = internalMatchAdapter;
        this.internalOddsAdapter = internalOddsAdapter;
        this.internalNewsAdapter = internalNewsAdapter;
        this.internalInjuryAdapter = internalInjuryAdapter;
        this.httpAdapter = httpAdapter;
        this.externalDataSourceMapper = externalDataSourceMapper;
    }

    public FetchResult<MatchItem> fetchMatches(Long dataSourceId, CrawlerQuery query) {
        if (dataSourceId == null) {
            return internalMatchAdapter.fetchMatches(query);
        }
        ExternalDataSource dataSource = externalDataSourceMapper.selectById(dataSourceId);
        if (dataSource == null || CrawlerDataSourceType.INTERNAL.equalsIgnoreCase(dataSource.getSourceType())) {
            return internalMatchAdapter.fetchMatches(query);
        }
        return httpAdapter.fetchMatches(dataSourceId, query);
    }

    public FetchResult<OddsItem> fetchOdds(Long dataSourceId, CrawlerQuery query) {
        if (dataSourceId == null) {
            return internalOddsAdapter.fetchOdds(query);
        }
        ExternalDataSource dataSource = externalDataSourceMapper.selectById(dataSourceId);
        if (dataSource == null || CrawlerDataSourceType.INTERNAL.equalsIgnoreCase(dataSource.getSourceType())) {
            return internalOddsAdapter.fetchOdds(query);
        }
        return httpAdapter.fetchOdds(dataSourceId, query);
    }

    public FetchResult<NewsItem> fetchNews(Long dataSourceId, CrawlerQuery query) {
        if (dataSourceId == null) {
            return internalNewsAdapter.fetchNews(query);
        }
        ExternalDataSource dataSource = externalDataSourceMapper.selectById(dataSourceId);
        if (dataSource == null || CrawlerDataSourceType.INTERNAL.equalsIgnoreCase(dataSource.getSourceType())) {
            return internalNewsAdapter.fetchNews(query);
        }
        return httpAdapter.fetchNews(dataSourceId, query);
    }

    public FetchResult<InjuryItem> fetchInjuries(Long dataSourceId, CrawlerQuery query) {
        if (dataSourceId == null) {
            return internalInjuryAdapter.fetchInjuries(query);
        }
        ExternalDataSource dataSource = externalDataSourceMapper.selectById(dataSourceId);
        if (dataSource == null || CrawlerDataSourceType.INTERNAL.equalsIgnoreCase(dataSource.getSourceType())) {
            return internalInjuryAdapter.fetchInjuries(query);
        }
        return httpAdapter.fetchInjuries(dataSourceId, query);
    }

    public List<SearchResultItem> fetchSearchResults(Long dataSourceId, CrawlerQuery query) {
        if (dataSourceId == null) {
            return internalNewsAdapter.searchInternal(query.getKeyword(),
                    query.getLimit() == null ? 5 : query.getLimit());
        }
        ExternalDataSource dataSource = externalDataSourceMapper.selectById(dataSourceId);
        if (dataSource == null || CrawlerDataSourceType.INTERNAL.equalsIgnoreCase(dataSource.getSourceType())) {
            return internalNewsAdapter.searchInternal(query.getKeyword(),
                    query.getLimit() == null ? 5 : query.getLimit());
        }
        return httpAdapter.fetchSearchResults(dataSourceId, query);
    }
}
