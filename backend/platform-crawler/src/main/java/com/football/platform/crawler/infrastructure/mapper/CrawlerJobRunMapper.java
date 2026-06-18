package com.football.platform.crawler.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.football.platform.crawler.domain.CrawlerJobRun;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CrawlerJobRunMapper extends BaseMapper<CrawlerJobRun> {
}
