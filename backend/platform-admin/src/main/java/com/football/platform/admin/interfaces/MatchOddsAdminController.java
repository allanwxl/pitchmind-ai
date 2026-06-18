package com.football.platform.admin.interfaces;

import com.football.platform.admin.audit.OperationAudit;
import com.football.platform.common.web.ApiResponse;
import com.football.platform.odds.application.MatchOddsApplicationService;
import com.football.platform.odds.interfaces.dto.MatchOddsRequest;
import com.football.platform.odds.interfaces.dto.MatchOddsResponse;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/matches/{matchId}/odds")
public class MatchOddsAdminController {

    private final MatchOddsApplicationService matchOddsApplicationService;

    public MatchOddsAdminController(MatchOddsApplicationService matchOddsApplicationService) {
        this.matchOddsApplicationService = matchOddsApplicationService;
    }

    @PostMapping
    @OperationAudit(module = "match_odds", action = "create", targetType = "football_match", summary = "新增赔率快照")
    public ApiResponse<MatchOddsResponse> create(
            @PathVariable Long matchId,
            @Valid @RequestBody MatchOddsRequest request
    ) {
        return ApiResponse.ok(matchOddsApplicationService.create(matchId, request));
    }

    @GetMapping
    public ApiResponse<List<MatchOddsResponse>> history(
            @PathVariable Long matchId,
            @RequestParam(required = false) String oddsType
    ) {
        return ApiResponse.ok(matchOddsApplicationService.history(matchId, oddsType));
    }
}
