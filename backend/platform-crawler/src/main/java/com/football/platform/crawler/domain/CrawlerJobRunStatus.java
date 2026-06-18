package com.football.platform.crawler.domain;

public final class CrawlerJobRunStatus {

    public static final String RUNNING = "running";
    public static final String SUCCESS = "success";
    public static final String FAILED = "failed";
    public static final String SKIPPED = "skipped";

    private CrawlerJobRunStatus() {
    }
}
