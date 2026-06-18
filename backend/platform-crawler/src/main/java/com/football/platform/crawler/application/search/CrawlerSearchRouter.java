package com.football.platform.crawler.application.search;

import com.football.platform.crawler.application.adapter.CrawlerDataRecord.SearchResultItem;
import com.football.platform.system.domain.SearchProvider;
import com.football.platform.system.infrastructure.mapper.SearchProviderMapper;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class CrawlerSearchRouter {

    private final SearchProviderMapper searchProviderMapper;
    private final HttpJsonSearchService httpJsonSearchService;
    private final InternalNewsDataSourceSearchAdapter internalAdapter;

    public CrawlerSearchRouter(
            SearchProviderMapper searchProviderMapper,
            HttpJsonSearchService httpJsonSearchService,
            InternalNewsDataSourceSearchAdapter internalAdapter
    ) {
        this.searchProviderMapper = searchProviderMapper;
        this.httpJsonSearchService = httpJsonSearchService;
        this.internalAdapter = internalAdapter;
    }

    public List<SearchResultItem> search(Long searchProviderId, String keyword, int limit) {
        if (searchProviderId == null) {
            return internalAdapter.search(keyword, limit);
        }
        SearchProvider provider = searchProviderMapper.selectById(searchProviderId);
        if (provider == null || provider.getStatus() == null || provider.getStatus() != 1) {
            return internalAdapter.search(keyword, limit);
        }
        String type = provider.getProviderType() == null ? "" : provider.getProviderType().toLowerCase();
        return switch (type) {
            case "tavily", "serpapi", "bing", "google", "custom" -> httpJsonSearchService.search(provider, keyword, limit);
            default -> internalAdapter.search(keyword, limit);
        };
    }
}
