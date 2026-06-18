package com.football.platform.crawler.infrastructure.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.football.platform.crawler.domain.CrawlerJob;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface CrawlerJobMapper extends BaseMapper<CrawlerJob> {
}
