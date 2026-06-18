package com.football.platform.admin.interfaces;

import com.football.platform.admin.audit.OperationAudit;
import com.football.platform.common.web.ApiResponse;
import com.football.platform.common.web.PageResult;
import com.football.platform.crawler.application.CrawlerJobApplicationService;
import com.football.platform.crawler.interfaces.dto.CrawlerJobRequest;
import com.football.platform.crawler.interfaces.dto.CrawlerJobResponse;
import com.football.platform.crawler.interfaces.dto.CrawlerJobRunResponse;
import com.football.platform.system.interfaces.dto.StatusUpdateRequest;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/crawler")
public class CrawlerAdminController {

    private final CrawlerJobApplicationService crawlerJobApplicationService;

    public CrawlerAdminController(CrawlerJobApplicationService crawlerJobApplicationService) {
        this.crawlerJobApplicationService = crawlerJobApplicationService;
    }

    @GetMapping("/jobs")
    public ApiResponse<List<CrawlerJobResponse>> list() {
        return ApiResponse.ok(crawlerJobApplicationService.list());
    }

    @GetMapping("/jobs/page")
    public ApiResponse<PageResult<CrawlerJobResponse>> page(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "20") long pageSize,
            @RequestParam(required = false) String jobType,
            @RequestParam(required = false) Integer enabled
    ) {
        return ApiResponse.ok(crawlerJobApplicationService.page(page, pageSize, jobType, enabled));
    }

    @PostMapping("/jobs")
    @OperationAudit(module = "crawler_job", action = "create", targetType = "crawler_job", summary = "新增采集任务")
    public ApiResponse<CrawlerJobResponse> create(@Valid @RequestBody CrawlerJobRequest request) {
        return ApiResponse.ok(crawlerJobApplicationService.create(request));
    }

    @PutMapping("/jobs/{id}")
    @OperationAudit(module = "crawler_job", action = "update", targetType = "crawler_job", summary = "修改采集任务")
    public ApiResponse<CrawlerJobResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody CrawlerJobRequest request
    ) {
        return ApiResponse.ok(crawlerJobApplicationService.update(id, request));
    }

    @PatchMapping("/jobs/{id}/status")
    @OperationAudit(module = "crawler_job", action = "status", targetType = "crawler_job", summary = "启停采集任务")
    public ApiResponse<CrawlerJobResponse> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusUpdateRequest request
    ) {
        return ApiResponse.ok(crawlerJobApplicationService.updateStatus(id, request.status()));
    }

    @DeleteMapping("/jobs/{id}")
    @OperationAudit(module = "crawler_job", action = "delete", targetType = "crawler_job", summary = "删除采集任务")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        crawlerJobApplicationService.delete(id);
        return ApiResponse.ok();
    }

    @PostMapping("/jobs/{id}/run")
    @OperationAudit(module = "crawler_job", action = "run", targetType = "crawler_job", summary = "手动执行采集任务")
    public ApiResponse<CrawlerJobRunResponse> runNow(@PathVariable Long id) {
        return ApiResponse.ok(crawlerJobApplicationService.runNow(id));
    }

    @GetMapping("/jobs/{id}/runs")
    public ApiResponse<PageResult<CrawlerJobRunResponse>> runs(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "20") long pageSize
    ) {
        return ApiResponse.ok(crawlerJobApplicationService.runs(id, page, pageSize));
    }

    @GetMapping("/jobs/{id}/runs/recent")
    public ApiResponse<List<CrawlerJobRunResponse>> recentRuns(
            @PathVariable Long id,
            @RequestParam(defaultValue = "10") int limit
    ) {
        return ApiResponse.ok(crawlerJobApplicationService.recentRuns(id, limit));
    }
}
