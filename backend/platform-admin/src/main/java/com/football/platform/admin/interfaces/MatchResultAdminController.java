package com.football.platform.admin.interfaces;

import com.football.platform.admin.audit.OperationAudit;
import com.football.platform.common.web.ApiResponse;
import com.football.platform.report.application.hit.MatchResultService;
import com.football.platform.report.interfaces.dto.MatchResultRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/matches")
public class MatchResultAdminController {

    private final MatchResultService matchResultService;

    public MatchResultAdminController(MatchResultService matchResultService) {
        this.matchResultService = matchResultService;
    }

    @PostMapping("/{id}/result")
    @OperationAudit(module = "match_result", action = "record", targetType = "football_match", summary = "录入比赛赛果")
    public ApiResponse<Void> recordResult(
            @PathVariable Long id,
            @Valid @RequestBody MatchResultRequest request
    ) {
        matchResultService.recordResult(id, request.homeScore(), request.awayScore(), request.source());
        return ApiResponse.ok();
    }
}
