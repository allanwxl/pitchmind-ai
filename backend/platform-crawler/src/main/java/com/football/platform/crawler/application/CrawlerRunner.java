package com.football.platform.crawler.application;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.football.platform.common.exception.BusinessException;
import com.football.platform.common.exception.CommonErrorCode;
import com.football.platform.common.trace.TraceContext;
import com.football.platform.crawler.application.adapter.CrawlerDataRecord;
import com.football.platform.crawler.application.adapter.CrawlerDataRecord.FetchResult;
import com.football.platform.crawler.application.adapter.CrawlerDataSourceFactory;
import com.football.platform.crawler.application.adapter.CrawlerQuery;
import com.football.platform.crawler.application.adapter.CrawlerDataRecord.MatchItem;
import com.football.platform.crawler.application.adapter.CrawlerDataRecord.OddsItem;
import com.football.platform.crawler.application.adapter.CrawlerDataRecord.SearchResultItem;
import com.football.platform.crawler.application.normalize.CrawlerDataNormalizer;
import com.football.platform.crawler.application.search.CrawlerSearchRouter;
import com.football.platform.crawler.domain.CrawlerJob;
import com.football.platform.crawler.domain.CrawlerJobRun;
import com.football.platform.crawler.domain.CrawlerJobRunStatus;
import com.football.platform.crawler.domain.CrawlerJobType;
import com.football.platform.crawler.infrastructure.mapper.CrawlerJobMapper;
import com.football.platform.crawler.infrastructure.mapper.CrawlerJobRunMapper;
import com.football.platform.crawler.interfaces.dto.CrawlerJobRunResponse;
import com.football.platform.match.domain.FootballMatch;
import com.football.platform.match.domain.MatchNews;
import com.football.platform.match.infrastructure.mapper.FootballMatchMapper;
import com.football.platform.match.infrastructure.mapper.MatchNewsMapper;
import com.football.platform.odds.domain.MatchOdds;
import com.football.platform.odds.infrastructure.mapper.MatchOddsMapper;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class CrawlerRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(CrawlerRunner.class);
    private static final int MAX_BACKOFF_MS = 9_000;

    private final CrawlerJobMapper crawlerJobMapper;
    private final CrawlerJobRunMapper crawlerJobRunMapper;
    private final FootballMatchMapper footballMatchMapper;
    private final MatchOddsMapper matchOddsMapper;
    private final MatchNewsMapper matchNewsMapper;
    private final CrawlerDataSourceFactory dataSourceFactory;
    private final CrawlerSearchRouter searchRouter;
    private final CrawlerDataNormalizer normalizer;
    private final ObjectMapper objectMapper;

    public CrawlerRunner(
            CrawlerJobMapper crawlerJobMapper,
            CrawlerJobRunMapper crawlerJobRunMapper,
            FootballMatchMapper footballMatchMapper,
            MatchOddsMapper matchOddsMapper,
            MatchNewsMapper matchNewsMapper,
            CrawlerDataSourceFactory dataSourceFactory,
            CrawlerSearchRouter searchRouter,
            CrawlerDataNormalizer normalizer,
            ObjectMapper objectMapper
    ) {
        this.crawlerJobMapper = crawlerJobMapper;
        this.crawlerJobRunMapper = crawlerJobRunMapper;
        this.footballMatchMapper = footballMatchMapper;
        this.matchOddsMapper = matchOddsMapper;
        this.matchNewsMapper = matchNewsMapper;
        this.dataSourceFactory = dataSourceFactory;
        this.searchRouter = searchRouter;
        this.normalizer = normalizer;
        this.objectMapper = objectMapper;
    }

    public CrawlerJobRunResponse runNow(Long jobId, String triggerType) {
        CrawlerJob job = crawlerJobMapper.selectById(jobId);
        if (job == null) {
            throw new BusinessException(CommonErrorCode.NOT_FOUND, "采集任务不存在");
        }
        return execute(job, triggerType == null ? "manual" : triggerType);
    }

    @Transactional
    public CrawlerJobRunResponse execute(CrawlerJob job, String triggerType) {
        CrawlerJobRun run = new CrawlerJobRun();
        run.setJobId(job.getId());
        run.setJobCode(job.getJobCode());
        run.setTriggerType(triggerType);
        run.setStartTime(LocalDateTime.now());
        run.setStatus(CrawlerJobRunStatus.RUNNING);
        run.setRetryCount(0);
        run.setSuccessCount(0);
        run.setFailureCount(0);
        run.setTraceId(TraceContext.getTraceId());
        crawlerJobRunMapper.insert(run);

        int successCount = 0;
        int failureCount = 0;
        String message = "";
        String errorMessage = null;
        Throwable lastError = null;
        try {
            int maxRetry = job.getMaxRetry() == null ? 0 : Math.max(0, job.getMaxRetry());
            for (int attempt = 0; attempt <= maxRetry; attempt++) {
                run.setRetryCount(attempt);
                try {
                    int[] counts = runOnce(job);
                    successCount += counts[0];
                    failureCount += counts[1];
                    message = "成功 " + successCount + " 条，失败 " + failureCount + " 条";
                    lastError = null;
                    break;
                } catch (Exception exception) {
                    lastError = exception;
                    LOGGER.warn("采集任务 {} 第 {} 次执行失败：{}", job.getJobCode(), attempt + 1, exception.getMessage());
                    if (attempt >= maxRetry) {
                        errorMessage = summarize(exception);
                        break;
                    }
                    sleepBackoff(attempt);
                }
            }
            run.setSuccessCount(successCount);
            run.setFailureCount(failureCount);
            run.setMessage(message);
            if (lastError == null) {
                run.setStatus(CrawlerJobRunStatus.SUCCESS);
            } else {
                run.setStatus(CrawlerJobRunStatus.FAILED);
                if (errorMessage == null) {
                    errorMessage = summarize(lastError);
                }
                run.setErrorMessage(errorMessage);
            }
        } finally {
            LocalDateTime end = LocalDateTime.now();
            run.setEndTime(end);
            run.setDurationMs((int) Duration.between(run.getStartTime(), end).toMillis());
            crawlerJobRunMapper.updateById(run);
            job.setLastRunAt(run.getStartTime());
            job.setLastRunStatus(run.getStatus());
            job.setLastRunId(run.getId());
            crawlerJobMapper.updateById(job);
        }

        return toResponse(run);
    }

    private int[] runOnce(CrawlerJob job) {
        String type = job.getJobType() == null ? "" : job.getJobType();
        CrawlerQuery query = parseQuery(job);
        return switch (type) {
            case CrawlerJobType.MATCH -> collectMatches(job, query);
            case CrawlerJobType.ODDS -> collectOdds(job, query);
            case CrawlerJobType.NEWS -> collectNews(job, query);
            case CrawlerJobType.INJURY -> collectInjuries(job, query);
            case CrawlerJobType.SEARCH -> collectSearch(job, query);
            default -> throw new BusinessException(CommonErrorCode.VALIDATION_FAILED, "不支持的采集类型: " + type);
        };
    }

    private int[] collectMatches(CrawlerJob job, CrawlerQuery query) {
        FetchResult<MatchItem> result = dataSourceFactory.fetchMatches(job.getDataSourceId(), query);
        int success = 0;
        int failure = 0;
        for (MatchItem item : result.items) {
            try {
                upsertMatch(item, result.source);
                success++;
            } catch (Exception exception) {
                failure++;
                LOGGER.warn("写入赛程失败: {}", exception.getMessage());
            }
        }
        return new int[] { success, failure };
    }

    private int[] collectOdds(CrawlerJob job, CrawlerQuery query) {
        FetchResult<OddsItem> result = dataSourceFactory.fetchOdds(job.getDataSourceId(), query);
        int success = 0;
        int failure = 0;
        for (OddsItem item : result.items) {
            try {
                Long matchId = resolveMatchId(item.matchExternalId);
                if (matchId == null) {
                    failure++;
                    continue;
                }
                MatchOdds odds = new MatchOdds();
                odds.setMatchId(matchId);
                odds.setOddsType(item.oddsType == null ? "win_draw_win" : item.oddsType);
                odds.setMarketName(item.marketName);
                odds.setHomeWin(item.homeWin);
                odds.setDraw(item.draw);
                odds.setAwayWin(item.awayWin);
                odds.setHomeLine(item.homeLine);
                odds.setAwayLine(item.awayLine);
                odds.setHandicap(item.handicap);
                odds.setOverUnderLine(item.overUnderLine);
                odds.setOverOdds(item.overOdds);
                odds.setUnderOdds(item.underOdds);
                odds.setSource(normalizer.normalizeSource(item.source, result.source));
                odds.setChangeDirection(item.changeDirection);
                odds.setCollectTime(item.collectTime == null ? LocalDateTime.now() : item.collectTime);
                matchOddsMapper.insert(odds);
                success++;
            } catch (Exception exception) {
                failure++;
                LOGGER.warn("写入赔率失败: {}", exception.getMessage());
            }
        }
        return new int[] { success, failure };
    }

    private int[] collectNews(CrawlerJob job, CrawlerQuery query) {
        List<FootballMatch> upcoming = upcomingMatches(query);
        int success = 0;
        int failure = 0;
        for (FootballMatch match : upcoming) {
            try {
                String keyword = buildKeyword(match);
                List<SearchResultItem> results = searchRouter.search(job.getSearchProviderId(), keyword, query.getLimit() == null ? 5 : query.getLimit());
                if (results.isEmpty()) {
                    success++;
                    continue;
                }
                for (SearchResultItem item : results) {
                    try {
                        MatchNews news = new MatchNews();
                        news.setMatchId(match.getId());
                        news.setTitle(item.title);
                        news.setUrl(item.url);
                        news.setSource(normalizer.normalizeSource(item.source, "search"));
                        news.setSummary(item.snippet);
                        String sentiment = normalizer.classifySentiment(item.title + " " + (item.snippet == null ? "" : item.snippet));
                        news.setSentiment(sentiment);
                        news.setImpactLevel(normalizer.classifyImpactLevel(item.title, sentiment));
                        news.setKeywords(keyword);
                        news.setPublishedAt(LocalDateTime.now());
                        matchNewsMapper.insert(news);
                        success++;
                    } catch (Exception exception) {
                        failure++;
                        LOGGER.warn("写入新闻失败: {}", exception.getMessage());
                    }
                }
            } catch (Exception exception) {
                failure++;
                LOGGER.warn("新闻采集失败 matchId={}：{}", match.getId(), exception.getMessage());
            }
        }
        return new int[] { success, failure };
    }

    private int[] collectInjuries(CrawlerJob job, CrawlerQuery query) {
        List<FootballMatch> upcoming = upcomingMatches(query);
        int success = 0;
        int failure = 0;
        for (FootballMatch match : upcoming) {
            try {
                CrawlerQuery inner = new CrawlerQuery();
                inner.setExternalMatchId(match.getId());
                FetchResult<CrawlerDataRecord.InjuryItem> result = dataSourceFactory.fetchInjuries(job.getDataSourceId(), inner);
                success += result.items.size();
            } catch (Exception exception) {
                failure++;
                LOGGER.warn("伤停采集失败: {}", exception.getMessage());
            }
        }
        return new int[] { success, failure };
    }

    private int[] collectSearch(CrawlerJob job, CrawlerQuery query) {
        List<SearchResultItem> results = searchRouter.search(job.getSearchProviderId(),
                query.getKeyword(),
                query.getLimit() == null ? 5 : query.getLimit());
        return new int[] { results.size(), 0 };
    }

    private CrawlerQuery parseQuery(CrawlerJob job) {
        CrawlerQuery query = new CrawlerQuery();
        if (StringUtils.hasText(job.getParamsJson())) {
            try {
                Map<String, Object> params = objectMapper.readValue(job.getParamsJson(), Map.class);
                Object league = params.get("league");
                if (league != null) {
                    query.setLeagueName(league.toString());
                }
                Object daysAhead = params.get("daysAhead");
                if (daysAhead instanceof Number number) {
                    query.setDaysAhead(number.intValue());
                } else if (daysAhead != null) {
                    try {
                        query.setDaysAhead(Integer.parseInt(daysAhead.toString()));
                    } catch (NumberFormatException ignored) {
                        // 忽略无法解析的值
                    }
                }
                Object limit = params.get("limit");
                if (limit instanceof Number number) {
                    query.setLimit(number.intValue());
                } else if (limit != null) {
                    try {
                        query.setLimit(Integer.parseInt(limit.toString()));
                    } catch (NumberFormatException ignored) {
                        // 忽略无法解析的值
                    }
                }
                Object keyword = params.get("keyword");
                if (keyword != null) {
                    query.setKeyword(keyword.toString());
                }
                Object oddsTypes = params.get("oddsTypes");
                if (oddsTypes instanceof List<?> list) {
                    query.setLimit(Math.min(list.size() * 4, 30));
                }
            } catch (Exception exception) {
                LOGGER.warn("解析任务参数失败: {}", exception.getMessage());
            }
        }
        if (query.getDaysAhead() == null) {
            query.setDaysAhead(7);
        }
        if (query.getLimit() == null) {
            query.setLimit(5);
        }
        return query;
    }

    private void upsertMatch(MatchItem item, String source) {
        if (!StringUtils.hasText(item.homeTeam) || !StringUtils.hasText(item.awayTeam) || item.matchTime == null) {
            throw new BusinessException(CommonErrorCode.VALIDATION_FAILED, "赛程数据不完整");
        }
        String leagueName = normalizer.normalizeLeagueName(item.leagueName);
        String homeTeam = normalizer.normalizeTeamName(item.homeTeam);
        String awayTeam = normalizer.normalizeTeamName(item.awayTeam);
        FootballMatch existing = footballMatchMapper.selectOne(new LambdaQueryWrapper<FootballMatch>()
                .eq(StringUtils.hasText(item.externalId), FootballMatch::getExternalId, item.externalId)
                .or(wrapper -> wrapper
                        .eq(FootballMatch::getLeagueName, leagueName)
                        .eq(FootballMatch::getMatchTime, item.matchTime)
                        .eq(FootballMatch::getHomeTeam, homeTeam)
                        .eq(FootballMatch::getAwayTeam, awayTeam))
                .last("LIMIT 1"));
        if (existing == null) {
            FootballMatch match = new FootballMatch();
            match.setExternalId(item.externalId);
            match.setLeagueName(leagueName);
            match.setSeason(item.season);
            match.setMatchTime(item.matchTime);
            match.setHomeTeam(homeTeam);
            match.setAwayTeam(awayTeam);
            match.setStatus(item.status == null ? "scheduled" : item.status);
            match.setHomeScore(item.homeScore);
            match.setAwayScore(item.awayScore);
            footballMatchMapper.insert(match);
            return;
        }
        existing.setExternalId(item.externalId);
        existing.setLeagueName(leagueName);
        existing.setSeason(item.season);
        existing.setMatchTime(item.matchTime);
        existing.setHomeTeam(homeTeam);
        existing.setAwayTeam(awayTeam);
        if (StringUtils.hasText(item.status)) {
            existing.setStatus(item.status);
        }
        if (item.homeScore != null) {
            existing.setHomeScore(item.homeScore);
        }
        if (item.awayScore != null) {
            existing.setAwayScore(item.awayScore);
        }
        footballMatchMapper.updateById(existing);
    }

    private Long resolveMatchId(Long externalId) {
        if (externalId == null) {
            return null;
        }
        FootballMatch match = footballMatchMapper.selectOne(new LambdaQueryWrapper<FootballMatch>()
                .eq(FootballMatch::getId, externalId)
                .last("LIMIT 1"));
        if (match != null) {
            return match.getId();
        }
        match = footballMatchMapper.selectOne(new LambdaQueryWrapper<FootballMatch>()
                .eq(FootballMatch::getExternalId, String.valueOf(externalId))
                .last("LIMIT 1"));
        return match == null ? null : match.getId();
    }

    private List<FootballMatch> upcomingMatches(CrawlerQuery query) {
        LocalDateTime start = LocalDateTime.now().toLocalDate().atStartOfDay();
        int days = query.getDaysAhead() == null ? 7 : Math.max(1, Math.min(query.getDaysAhead(), 30));
        return footballMatchMapper.selectList(new LambdaQueryWrapper<FootballMatch>()
                .ge(FootballMatch::getMatchTime, start)
                .lt(FootballMatch::getMatchTime, start.plusDays(days))
                .orderByAsc(FootballMatch::getMatchTime)
                .last("LIMIT 50"));
    }

    private String buildKeyword(FootballMatch match) {
        String league = match.getLeagueName() == null ? "" : match.getLeagueName();
        String home = match.getHomeTeam() == null ? "" : match.getHomeTeam();
        String away = match.getAwayTeam() == null ? "" : match.getAwayTeam();
        return (league + " " + home + " 对阵 " + away).trim();
    }

    private void sleepBackoff(int attempt) {
        long delay = (long) Math.min(MAX_BACKOFF_MS, 1_000L * Math.pow(3, attempt));
        try {
            Thread.sleep(delay);
        } catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
        }
    }

    private String summarize(Throwable throwable) {
        String message = throwable == null ? "" : throwable.getMessage();
        if (message == null) {
            message = throwable.getClass().getSimpleName();
        }
        return message.length() > 500 ? message.substring(0, 500) : message;
    }

    public CrawlerJobRunResponse toResponse(CrawlerJobRun run) {
        return new CrawlerJobRunResponse(
                run.getId(),
                run.getJobId(),
                run.getJobCode(),
                run.getTriggerType(),
                run.getStartTime(),
                run.getEndTime(),
                run.getDurationMs(),
                run.getStatus(),
                run.getRetryCount(),
                run.getSuccessCount(),
                run.getFailureCount(),
                run.getMessage(),
                run.getErrorMessage(),
                run.getTraceId(),
                run.getCreatedAt()
        );
    }
}
