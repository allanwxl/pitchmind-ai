package com.football.platform.admin.interfaces;

import com.football.platform.admin.audit.OperationAudit;
import com.football.platform.common.web.ApiResponse;
import com.football.platform.common.web.PageResult;
import com.football.platform.match.application.FootballMatchApplicationService;
import com.football.platform.match.interfaces.dto.MatchQuery;
import com.football.platform.match.interfaces.dto.MatchRequest;
import com.football.platform.match.interfaces.dto.MatchResponse;
import jakarta.validation.Valid;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/matches")
public class MatchAdminController {

    private final FootballMatchApplicationService footballMatchApplicationService;

    public MatchAdminController(FootballMatchApplicationService footballMatchApplicationService) {
        this.footballMatchApplicationService = footballMatchApplicationService;
    }

    @GetMapping
    public ApiResponse<PageResult<MatchResponse>> page(
            @RequestParam(required = false) Long page,
            @RequestParam(required = false) Long pageSize,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) Long teamId,
            @RequestParam(required = false) String leagueName,
            @RequestParam(required = false) String status
    ) {
        return ApiResponse.ok(footballMatchApplicationService.page(new MatchQuery(
                page,
                pageSize,
                date,
                teamId,
                leagueName,
                status
        )));
    }

    @GetMapping("/{id}")
    public ApiResponse<MatchResponse> get(@PathVariable Long id) {
        return ApiResponse.ok(footballMatchApplicationService.get(id));
    }

    @PostMapping
    @OperationAudit(module = "match", action = "create", targetType = "football_match", summary = "新增比赛")
    public ApiResponse<MatchResponse> create(@Valid @RequestBody MatchRequest request) {
        return ApiResponse.ok(footballMatchApplicationService.create(request));
    }

    @PutMapping("/{id}")
    @OperationAudit(module = "match", action = "update", targetType = "football_match", summary = "修改比赛")
    public ApiResponse<MatchResponse> update(@PathVariable Long id, @Valid @RequestBody MatchRequest request) {
        return ApiResponse.ok(footballMatchApplicationService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @OperationAudit(module = "match", action = "delete", targetType = "football_match", summary = "删除比赛")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        footballMatchApplicationService.delete(id);
        return ApiResponse.ok();
    }
}
