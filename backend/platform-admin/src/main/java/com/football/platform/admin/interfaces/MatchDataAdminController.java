package com.football.platform.admin.interfaces;

import com.football.platform.admin.audit.OperationAudit;
import com.football.platform.common.web.ApiResponse;
import com.football.platform.common.web.PageResult;
import com.football.platform.match.application.MatchDataApplicationService;
import com.football.platform.match.interfaces.dto.HeadToHeadRequest;
import com.football.platform.match.interfaces.dto.HeadToHeadResponse;
import com.football.platform.match.interfaces.dto.InjuryRequest;
import com.football.platform.match.interfaces.dto.InjuryResponse;
import com.football.platform.match.interfaces.dto.LeagueRequest;
import com.football.platform.match.interfaces.dto.LeagueResponse;
import com.football.platform.match.interfaces.dto.NewsRequest;
import com.football.platform.match.interfaces.dto.NewsResponse;
import com.football.platform.match.interfaces.dto.PlayerRequest;
import com.football.platform.match.interfaces.dto.PlayerResponse;
import com.football.platform.match.interfaces.dto.RecentFormRequest;
import com.football.platform.match.interfaces.dto.RecentFormResponse;
import com.football.platform.match.interfaces.dto.TeamRequest;
import com.football.platform.match.interfaces.dto.TeamResponse;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/match-data")
public class MatchDataAdminController {

    private final MatchDataApplicationService matchDataApplicationService;

    public MatchDataAdminController(MatchDataApplicationService matchDataApplicationService) {
        this.matchDataApplicationService = matchDataApplicationService;
    }

    @GetMapping("/leagues")
    public ApiResponse<PageResult<LeagueResponse>> leagues(
            @RequestParam(required = false) Long page,
            @RequestParam(required = false) Long pageSize,
            @RequestParam(required = false) String keyword
    ) {
        return ApiResponse.ok(matchDataApplicationService.leagues(page, pageSize, keyword));
    }

    @GetMapping("/leagues/options")
    public ApiResponse<List<LeagueResponse>> leagueOptions() {
        return ApiResponse.ok(matchDataApplicationService.activeLeagues());
    }

    @PostMapping("/leagues")
    @OperationAudit(module = "match_data", action = "create_league", targetType = "football_league", summary = "新增赛事")
    public ApiResponse<LeagueResponse> createLeague(@Valid @RequestBody LeagueRequest request) {
        return ApiResponse.ok(matchDataApplicationService.createLeague(request));
    }

    @PutMapping("/leagues/{id}")
    @OperationAudit(module = "match_data", action = "update_league", targetType = "football_league", summary = "修改赛事")
    public ApiResponse<LeagueResponse> updateLeague(@PathVariable Long id, @Valid @RequestBody LeagueRequest request) {
        return ApiResponse.ok(matchDataApplicationService.updateLeague(id, request));
    }

    @DeleteMapping("/leagues/{id}")
    @OperationAudit(module = "match_data", action = "delete_league", targetType = "football_league", summary = "删除赛事")
    public ApiResponse<Void> deleteLeague(@PathVariable Long id) {
        matchDataApplicationService.deleteLeague(id);
        return ApiResponse.ok();
    }

    @GetMapping("/teams")
    public ApiResponse<PageResult<TeamResponse>> teams(
            @RequestParam(required = false) Long page,
            @RequestParam(required = false) Long pageSize,
            @RequestParam(required = false) Long leagueId,
            @RequestParam(required = false) String keyword
    ) {
        return ApiResponse.ok(matchDataApplicationService.teams(page, pageSize, leagueId, keyword));
    }

    @GetMapping("/teams/options")
    public ApiResponse<List<TeamResponse>> teamOptions(
            @RequestParam(required = false) Long leagueId,
            @RequestParam(required = false) String keyword
    ) {
        return ApiResponse.ok(matchDataApplicationService.activeTeams(leagueId, keyword));
    }

    @PostMapping("/teams")
    @OperationAudit(module = "match_data", action = "create_team", targetType = "football_team", summary = "新增球队")
    public ApiResponse<TeamResponse> createTeam(@Valid @RequestBody TeamRequest request) {
        return ApiResponse.ok(matchDataApplicationService.createTeam(request));
    }

    @PutMapping("/teams/{id}")
    @OperationAudit(module = "match_data", action = "update_team", targetType = "football_team", summary = "修改球队")
    public ApiResponse<TeamResponse> updateTeam(@PathVariable Long id, @Valid @RequestBody TeamRequest request) {
        return ApiResponse.ok(matchDataApplicationService.updateTeam(id, request));
    }

    @DeleteMapping("/teams/{id}")
    @OperationAudit(module = "match_data", action = "delete_team", targetType = "football_team", summary = "删除球队")
    public ApiResponse<Void> deleteTeam(@PathVariable Long id) {
        matchDataApplicationService.deleteTeam(id);
        return ApiResponse.ok();
    }

    @GetMapping("/players")
    public ApiResponse<PageResult<PlayerResponse>> players(
            @RequestParam(required = false) Long page,
            @RequestParam(required = false) Long pageSize,
            @RequestParam(required = false) Long teamId,
            @RequestParam(required = false) String keyword
    ) {
        return ApiResponse.ok(matchDataApplicationService.players(page, pageSize, teamId, keyword));
    }

    @PostMapping("/players")
    @OperationAudit(module = "match_data", action = "create_player", targetType = "football_player", summary = "新增球员")
    public ApiResponse<PlayerResponse> createPlayer(@Valid @RequestBody PlayerRequest request) {
        return ApiResponse.ok(matchDataApplicationService.createPlayer(request));
    }

    @PutMapping("/players/{id}")
    @OperationAudit(module = "match_data", action = "update_player", targetType = "football_player", summary = "修改球员")
    public ApiResponse<PlayerResponse> updatePlayer(@PathVariable Long id, @Valid @RequestBody PlayerRequest request) {
        return ApiResponse.ok(matchDataApplicationService.updatePlayer(id, request));
    }

    @DeleteMapping("/players/{id}")
    @OperationAudit(module = "match_data", action = "delete_player", targetType = "football_player", summary = "删除球员")
    public ApiResponse<Void> deletePlayer(@PathVariable Long id) {
        matchDataApplicationService.deletePlayer(id);
        return ApiResponse.ok();
    }

    @GetMapping("/injuries")
    public ApiResponse<PageResult<InjuryResponse>> injuries(
            @RequestParam(required = false) Long page,
            @RequestParam(required = false) Long pageSize,
            @RequestParam(required = false) Long matchId,
            @RequestParam(required = false) Long teamId
    ) {
        return ApiResponse.ok(matchDataApplicationService.injuries(page, pageSize, matchId, teamId));
    }

    @PostMapping("/injuries")
    @OperationAudit(module = "match_data", action = "create_injury", targetType = "player_injury", summary = "新增伤停")
    public ApiResponse<InjuryResponse> createInjury(@Valid @RequestBody InjuryRequest request) {
        return ApiResponse.ok(matchDataApplicationService.createInjury(request));
    }

    @PutMapping("/injuries/{id}")
    @OperationAudit(module = "match_data", action = "update_injury", targetType = "player_injury", summary = "修改伤停")
    public ApiResponse<InjuryResponse> updateInjury(@PathVariable Long id, @Valid @RequestBody InjuryRequest request) {
        return ApiResponse.ok(matchDataApplicationService.updateInjury(id, request));
    }

    @DeleteMapping("/injuries/{id}")
    @OperationAudit(module = "match_data", action = "delete_injury", targetType = "player_injury", summary = "删除伤停")
    public ApiResponse<Void> deleteInjury(@PathVariable Long id) {
        matchDataApplicationService.deleteInjury(id);
        return ApiResponse.ok();
    }

    @GetMapping("/news")
    public ApiResponse<PageResult<NewsResponse>> news(
            @RequestParam(required = false) Long page,
            @RequestParam(required = false) Long pageSize,
            @RequestParam(required = false) Long matchId,
            @RequestParam(required = false) Long teamId,
            @RequestParam(required = false) String keyword
    ) {
        return ApiResponse.ok(matchDataApplicationService.news(page, pageSize, matchId, teamId, keyword));
    }

    @PostMapping("/news")
    @OperationAudit(module = "match_data", action = "create_news", targetType = "match_news", summary = "新增比赛新闻")
    public ApiResponse<NewsResponse> createNews(@Valid @RequestBody NewsRequest request) {
        return ApiResponse.ok(matchDataApplicationService.createNews(request));
    }

    @PutMapping("/news/{id}")
    @OperationAudit(module = "match_data", action = "update_news", targetType = "match_news", summary = "修改比赛新闻")
    public ApiResponse<NewsResponse> updateNews(@PathVariable Long id, @Valid @RequestBody NewsRequest request) {
        return ApiResponse.ok(matchDataApplicationService.updateNews(id, request));
    }

    @DeleteMapping("/news/{id}")
    @OperationAudit(module = "match_data", action = "delete_news", targetType = "match_news", summary = "删除比赛新闻")
    public ApiResponse<Void> deleteNews(@PathVariable Long id) {
        matchDataApplicationService.deleteNews(id);
        return ApiResponse.ok();
    }

    @GetMapping("/head-to-head")
    public ApiResponse<PageResult<HeadToHeadResponse>> headToHead(
            @RequestParam(required = false) Long page,
            @RequestParam(required = false) Long pageSize,
            @RequestParam(required = false) Long teamId,
            @RequestParam(required = false) String keyword
    ) {
        return ApiResponse.ok(matchDataApplicationService.headToHead(page, pageSize, teamId, keyword));
    }

    @PostMapping("/head-to-head")
    @OperationAudit(module = "match_data", action = "create_head_to_head", targetType = "head_to_head_record", summary = "新增历史交锋")
    public ApiResponse<HeadToHeadResponse> createHeadToHead(@Valid @RequestBody HeadToHeadRequest request) {
        return ApiResponse.ok(matchDataApplicationService.createHeadToHead(request));
    }

    @PutMapping("/head-to-head/{id}")
    @OperationAudit(module = "match_data", action = "update_head_to_head", targetType = "head_to_head_record", summary = "修改历史交锋")
    public ApiResponse<HeadToHeadResponse> updateHeadToHead(@PathVariable Long id, @Valid @RequestBody HeadToHeadRequest request) {
        return ApiResponse.ok(matchDataApplicationService.updateHeadToHead(id, request));
    }

    @DeleteMapping("/head-to-head/{id}")
    @OperationAudit(module = "match_data", action = "delete_head_to_head", targetType = "head_to_head_record", summary = "删除历史交锋")
    public ApiResponse<Void> deleteHeadToHead(@PathVariable Long id) {
        matchDataApplicationService.deleteHeadToHead(id);
        return ApiResponse.ok();
    }

    @GetMapping("/recent-forms")
    public ApiResponse<PageResult<RecentFormResponse>> recentForms(
            @RequestParam(required = false) Long page,
            @RequestParam(required = false) Long pageSize,
            @RequestParam(required = false) Long teamId,
            @RequestParam(required = false) String keyword
    ) {
        return ApiResponse.ok(matchDataApplicationService.recentForms(page, pageSize, teamId, keyword));
    }

    @PostMapping("/recent-forms")
    @OperationAudit(module = "match_data", action = "create_recent_form", targetType = "team_recent_form", summary = "新增近期战绩")
    public ApiResponse<RecentFormResponse> createRecentForm(@Valid @RequestBody RecentFormRequest request) {
        return ApiResponse.ok(matchDataApplicationService.createRecentForm(request));
    }

    @PutMapping("/recent-forms/{id}")
    @OperationAudit(module = "match_data", action = "update_recent_form", targetType = "team_recent_form", summary = "修改近期战绩")
    public ApiResponse<RecentFormResponse> updateRecentForm(@PathVariable Long id, @Valid @RequestBody RecentFormRequest request) {
        return ApiResponse.ok(matchDataApplicationService.updateRecentForm(id, request));
    }

    @DeleteMapping("/recent-forms/{id}")
    @OperationAudit(module = "match_data", action = "delete_recent_form", targetType = "team_recent_form", summary = "删除近期战绩")
    public ApiResponse<Void> deleteRecentForm(@PathVariable Long id) {
        matchDataApplicationService.deleteRecentForm(id);
        return ApiResponse.ok();
    }
}
