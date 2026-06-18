package com.football.platform.crawler.application;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.football.platform.crawler.domain.CrawlerJob;
import com.football.platform.crawler.infrastructure.mapper.CrawlerJobMapper;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.support.CronExpression;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class CrawlerScheduler {

    private static final Logger LOGGER = LoggerFactory.getLogger(CrawlerScheduler.class);
    private static final ZoneId ZONE = ZoneId.systemDefault();
    private static final Map<Long, LocalDateTime> LAST_FIRE_AT = new HashMap<>();

    private final CrawlerJobMapper crawlerJobMapper;
    private final CrawlerRunner crawlerRunner;

    public CrawlerScheduler(CrawlerJobMapper crawlerJobMapper, CrawlerRunner crawlerRunner) {
        this.crawlerJobMapper = crawlerJobMapper;
        this.crawlerRunner = crawlerRunner;
    }

    @Scheduled(fixedDelayString = "PT60S", initialDelay = 30_000L)
    public void dispatch() {
        List<CrawlerJob> jobs = crawlerJobMapper.selectList(new LambdaQueryWrapper<CrawlerJob>()
                .eq(CrawlerJob::getEnabled, 1));
        LocalDateTime now = LocalDateTime.now(ZONE);
        for (CrawlerJob job : jobs) {
            if (!shouldFire(job, now)) {
                continue;
            }
            try {
                crawlerRunner.runNow(job.getId(), "cron");
            } catch (Exception exception) {
                LOGGER.warn("采集任务 {} 自动执行失败: {}", job.getJobCode(), exception.getMessage());
            }
        }
    }

    private boolean shouldFire(CrawlerJob job, LocalDateTime now) {
        if (!StringUtils.hasText(job.getCronExpression())) {
            return false;
        }
        CronExpression expression;
        try {
            expression = parseCron(job.getCronExpression());
        } catch (Exception exception) {
            LOGGER.warn("采集任务 {} cron 解析失败: {}", job.getJobCode(), exception.getMessage());
            return false;
        }
        LocalDateTime next = expression.next(now.minus(Duration.ofSeconds(1)));
        if (next == null) {
            return false;
        }
        LocalDateTime lastFire = LAST_FIRE_AT.get(job.getId());
        boolean due = lastFire == null || !next.isAfter(now) && next.isAfter(lastFire);
        if (due) {
            LAST_FIRE_AT.put(job.getId(), now);
        }
        return due;
    }

    private CronExpression parseCron(String expression) {
        String normalized = expression.trim();
        if (normalized.split("\\s+").length == 5) {
            normalized = "0 " + normalized;
        }
        return CronExpression.parse(normalized);
    }
}
