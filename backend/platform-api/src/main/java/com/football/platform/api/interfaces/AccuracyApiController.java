package com.football.platform.api.interfaces;

import com.football.platform.common.web.ApiResponse;
import com.football.platform.report.application.statistics.AccuracyStatisticsService;
import com.football.platform.report.interfaces.dto.AccuracyOverviewResponse;
import java.time.LocalDateTime;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/accuracy")
public class AccuracyApiController {

    private final AccuracyStatisticsService accuracyStatisticsService;

    public AccuracyApiController(AccuracyStatisticsService accuracyStatisticsService) {
        this.accuracyStatisticsService = accuracyStatisticsService;
    }

    @GetMapping("/overview")
    public ApiResponse<AccuracyOverviewResponse> overview(
            @RequestParam(required = false) LocalDateTime startTime,
            @RequestParam(required = false) LocalDateTime endTime
    ) {
        AccuracyOverviewResponse overview = accuracyStatisticsService.overview(startTime, endTime);
        return ApiResponse.ok(new AccuracyOverviewResponse(
                overview.totalReports(),
                overview.evaluatedReports(),
                overview.winDrawWinHitRate(),
                overview.scoreHitRate(),
                overview.anyHitRate(),
                overview.averageConfidence(),
                overview.wilsonLower(),
                overview.wilsonUpper(),
                overview.riskDistribution()
        ));
    }
}
