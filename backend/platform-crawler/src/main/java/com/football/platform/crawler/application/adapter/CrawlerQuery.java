package com.football.platform.crawler.application.adapter;

public class CrawlerQuery {

    private String leagueName;
    private Integer daysAhead;
    private Integer limit;
    private String keyword;
    private Long externalMatchId;

    public String getLeagueName() {
        return leagueName;
    }

    public void setLeagueName(String leagueName) {
        this.leagueName = leagueName;
    }

    public Integer getDaysAhead() {
        return daysAhead;
    }

    public void setDaysAhead(Integer daysAhead) {
        this.daysAhead = daysAhead;
    }

    public Integer getLimit() {
        return limit;
    }

    public void setLimit(Integer limit) {
        this.limit = limit;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public Long getExternalMatchId() {
        return externalMatchId;
    }

    public void setExternalMatchId(Long externalMatchId) {
        this.externalMatchId = externalMatchId;
    }
}
