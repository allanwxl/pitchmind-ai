package com.football.platform.admin.interfaces;

import com.football.platform.admin.audit.OperationAudit;
import com.football.platform.common.web.ApiResponse;
import com.football.platform.common.web.PageResult;
import com.football.platform.report.application.AiAnalysisReportApplicationService;
import com.football.platform.report.interfaces.dto.GenerateReportRequest;
import com.football.platform.report.interfaces.dto.RejectReportRequest;
import com.football.platform.report.interfaces.dto.ReportResponse;
import com.football.platform.report.interfaces.dto.ReviewRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/reports")
@Tag(name = "AI 报告管理", description = "报告生成、送审、发布、驳回与查询")
public class AiReportAdminController {

    private final AiAnalysisReportApplicationService reportApplicationService;

    public AiReportAdminController(AiAnalysisReportApplicationService reportApplicationService) {
        this.reportApplicationService = reportApplicationService;
    }

    @GetMapping
    @Operation(summary = "分页查询报告")
    public ApiResponse<PageResult<ReportResponse>> page(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "20") long pageSize,
            @RequestParam(required = false) Long matchId,
            @RequestParam(required = false) String status
    ) {
        return ApiResponse.ok(reportApplicationService.page(page, pageSize, matchId, status));
    }

    @GetMapping("/{id}")
    @Operation(summary = "报告详情")
    public ApiResponse<ReportResponse> get(@PathVariable Long id) {
        return ApiResponse.ok(reportApplicationService.get(id));
    }

    @PostMapping("/generate")
    @Operation(summary = "手动生成报告")
    @OperationAudit(module = "report", action = "generate", targetType = "ai_analysis_report", summary = "生成 AI 分析报告")
    public ApiResponse<ReportResponse> generate(@Valid @RequestBody GenerateReportRequest request) {
        return ApiResponse.ok(reportApplicationService.generate(request));
    }

    @PostMapping("/{id}/submit-review")
    @Operation(summary = "报告送审")
    @OperationAudit(module = "report", action = "submit_review", targetType = "ai_analysis_report", summary = "送审 AI 分析报告")
    public ApiResponse<ReportResponse> submitForReview(
            @PathVariable Long id,
            @Valid @RequestBody ReviewRequest request
    ) {
        return ApiResponse.ok(reportApplicationService.submitForReview(id, request));
    }

    @PostMapping("/{id}/publish")
    @Operation(summary = "发布报告到用户端")
    @OperationAudit(module = "report", action = "publish", targetType = "ai_analysis_report", summary = "发布 AI 分析报告")
    public ApiResponse<Void> publish(@PathVariable Long id) {
        reportApplicationService.publish(id);
        return ApiResponse.ok();
    }

    @PostMapping("/{id}/reject")
    @Operation(summary = "驳回报告（需填原因）")
    @OperationAudit(module = "report", action = "reject", targetType = "ai_analysis_report", summary = "驳回 AI 分析报告")
    public ApiResponse<Void> reject(
            @PathVariable Long id,
            @Valid @RequestBody RejectReportRequest request
    ) {
        reportApplicationService.reject(id, request);
        return ApiResponse.ok();
    }
}
