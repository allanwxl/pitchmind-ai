package com.football.platform.admin.interfaces;

import com.football.platform.common.web.ApiResponse;
import com.football.platform.report.application.statistics.AccuracyStatisticsService;
import com.football.platform.report.interfaces.dto.AccuracyBreakdownItem;
import com.football.platform.report.interfaces.dto.AccuracyOverviewResponse;
import com.football.platform.report.interfaces.dto.AccuracyRecord;
import com.football.platform.report.interfaces.dto.BiasAnalysisResponse;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/hit-rate")
public class HitRateAdminController {

    private final AccuracyStatisticsService accuracyStatisticsService;

    public HitRateAdminController(AccuracyStatisticsService accuracyStatisticsService) {
        this.accuracyStatisticsService = accuracyStatisticsService;
    }

    @GetMapping("/overview")
    public ApiResponse<AccuracyOverviewResponse> overview(
            @RequestParam(required = false) LocalDateTime startTime,
            @RequestParam(required = false) LocalDateTime endTime
    ) {
        return ApiResponse.ok(accuracyStatisticsService.overview(startTime, endTime));
    }

    @GetMapping("/breakdown")
    public ApiResponse<List<AccuracyBreakdownItem>> breakdown(
            @RequestParam(required = false) String groupBy,
            @RequestParam(required = false) LocalDateTime startTime,
            @RequestParam(required = false) LocalDateTime endTime
    ) {
        return ApiResponse.ok(accuracyStatisticsService.breakdown(groupBy, startTime, endTime));
    }

    @GetMapping("/records")
    public ApiResponse<List<AccuracyRecord>> records(
            @RequestParam(required = false) LocalDateTime startTime,
            @RequestParam(required = false) LocalDateTime endTime,
            @RequestParam(defaultValue = "50") int limit
    ) {
        return ApiResponse.ok(accuracyStatisticsService.listRecords(startTime, endTime, limit));
    }

    @GetMapping("/bias")
    public ApiResponse<BiasAnalysisResponse> bias(
            @RequestParam(required = false) LocalDateTime startTime,
            @RequestParam(required = false) LocalDateTime endTime
    ) {
        return ApiResponse.ok(accuracyStatisticsService.biasAnalysis(startTime, endTime));
    }

    @GetMapping("/export")
    public ResponseEntity<ByteArrayResource> export(
            @RequestParam(required = false) LocalDateTime startTime,
            @RequestParam(required = false) LocalDateTime endTime
    ) throws IOException {
        byte[] payload = accuracyStatisticsService.exportCsv(startTime, endTime);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("text/csv;charset=UTF-8"));
        headers.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"hit-rate-export.csv\"");
        return ResponseEntity.ok()
                .headers(headers)
                .contentLength(payload.length)
                .body(new ByteArrayResource(payload));
    }
}
