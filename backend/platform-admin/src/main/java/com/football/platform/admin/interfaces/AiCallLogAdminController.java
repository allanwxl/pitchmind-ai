package com.football.platform.admin.interfaces;

import com.football.platform.ai.application.AiCallLogApplicationService;
import com.football.platform.ai.interfaces.dto.AiCallLogResponse;
import com.football.platform.ai.interfaces.dto.AiCallLogSummaryResponse;
import com.football.platform.common.web.ApiResponse;
import com.football.platform.common.web.PageResult;
import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/logs/ai-calls")
public class AiCallLogAdminController {

    private final AiCallLogApplicationService aiCallLogApplicationService;

    public AiCallLogAdminController(AiCallLogApplicationService aiCallLogApplicationService) {
        this.aiCallLogApplicationService = aiCallLogApplicationService;
    }

    @GetMapping
    public ApiResponse<PageResult<AiCallLogResponse>> page(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "20") long pageSize,
            @RequestParam(required = false) Long providerId,
            @RequestParam(required = false) Long agentId,
            @RequestParam(required = false) Long matchId,
            @RequestParam(required = false) Integer success,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime
    ) {
        return ApiResponse.ok(aiCallLogApplicationService.page(page, pageSize, providerId, agentId, matchId, success, startTime, endTime));
    }

    @GetMapping("/summary")
    public ApiResponse<AiCallLogSummaryResponse> summary(
            @RequestParam(required = false) Long providerId,
            @RequestParam(required = false) Long agentId,
            @RequestParam(required = false) Long matchId,
            @RequestParam(required = false) Integer success,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime
    ) {
        return ApiResponse.ok(aiCallLogApplicationService.summary(providerId, agentId, matchId, success, startTime, endTime));
    }

    @GetMapping("/{id}")
    public ApiResponse<AiCallLogResponse> get(@PathVariable Long id) {
        return ApiResponse.ok(aiCallLogApplicationService.get(id));
    }
}
