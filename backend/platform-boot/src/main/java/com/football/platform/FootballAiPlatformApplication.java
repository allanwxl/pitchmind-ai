package com.football.platform;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.mybatis.spring.annotation.MapperScan;

@MapperScan({
        "com.football.platform.auth.infrastructure.mapper",
        "com.football.platform.system.infrastructure.mapper",
        "com.football.platform.match.infrastructure.mapper",
        "com.football.platform.odds.infrastructure.mapper",
        "com.football.platform.ai.infrastructure.mapper",
        "com.football.platform.report.infrastructure.mapper",
        "com.football.platform.crawler.infrastructure.mapper"
})
@EnableScheduling
@SpringBootApplication
public class FootballAiPlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(FootballAiPlatformApplication.class, args);
    }
}
