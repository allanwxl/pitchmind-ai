package com.football.platform.admin.interfaces;

import com.football.platform.admin.application.OverviewDashboardService;
import com.football.platform.common.web.ApiResponse;
import com.football.platform.admin.interfaces.dto.OverviewDashboardResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/overview")
public class OverviewAdminController {

    private final OverviewDashboardService overviewDashboardService;

    public OverviewAdminController(OverviewDashboardService overviewDashboardService) {
        this.overviewDashboardService = overviewDashboardService;
    }

    @GetMapping("/dashboard")
    public ApiResponse<OverviewDashboardResponse> dashboard() {
        return ApiResponse.ok(overviewDashboardService.dashboard());
    }
}
