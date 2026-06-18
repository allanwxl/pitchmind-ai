package com.football.platform.api.interfaces;

import com.football.platform.common.web.ApiResponse;
import com.football.platform.odds.application.MatchOddsApplicationService;
import com.football.platform.odds.interfaces.dto.MatchOddsResponse;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/matches/{matchId}/odds")
public class OddsApiController {

    private final MatchOddsApplicationService matchOddsApplicationService;

    public OddsApiController(MatchOddsApplicationService matchOddsApplicationService) {
        this.matchOddsApplicationService = matchOddsApplicationService;
    }

    @GetMapping("/history")
    public ApiResponse<List<MatchOddsResponse>> history(
            @PathVariable Long matchId,
            @RequestParam(required = false) String oddsType
    ) {
        return ApiResponse.ok(matchOddsApplicationService.history(matchId, oddsType));
    }
}

