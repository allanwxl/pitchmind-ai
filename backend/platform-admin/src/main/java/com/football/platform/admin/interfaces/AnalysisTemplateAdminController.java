package com.football.platform.admin.interfaces;

import com.football.platform.admin.audit.OperationAudit;
import com.football.platform.common.web.ApiResponse;
import com.football.platform.system.application.AnalysisTemplateApplicationService;
import com.football.platform.system.interfaces.dto.AnalysisTemplateRequest;
import com.football.platform.system.interfaces.dto.AnalysisTemplateResponse;
import com.football.platform.system.interfaces.dto.StatusUpdateRequest;
import jakarta.validation.Valid;
import java.util.List;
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
@RequestMapping("/admin/analysis/templates")
public class AnalysisTemplateAdminController {

    private final AnalysisTemplateApplicationService analysisTemplateApplicationService;

    public AnalysisTemplateAdminController(AnalysisTemplateApplicationService analysisTemplateApplicationService) {
        this.analysisTemplateApplicationService = analysisTemplateApplicationService;
    }

    @GetMapping
    public ApiResponse<List<AnalysisTemplateResponse>> list(
            @RequestParam(required = false) String templateType,
            @RequestParam(required = false) String scene,
            @RequestParam(required = false) Integer status
    ) {
        return ApiResponse.ok(analysisTemplateApplicationService.list(templateType, scene, status));
    }

    @PostMapping
    @OperationAudit(module = "analysis_template", action = "create", targetType = "analysis_template", summary = "新增分析模板")
    public ApiResponse<AnalysisTemplateResponse> create(@Valid @RequestBody AnalysisTemplateRequest request) {
        return ApiResponse.ok(analysisTemplateApplicationService.create(request));
    }

    @PutMapping("/{id}")
    @OperationAudit(module = "analysis_template", action = "update", targetType = "analysis_template", summary = "修改分析模板")
    public ApiResponse<AnalysisTemplateResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody AnalysisTemplateRequest request
    ) {
        return ApiResponse.ok(analysisTemplateApplicationService.update(id, request));
    }

    @PatchMapping("/{id}/status")
    @OperationAudit(module = "analysis_template", action = "status", targetType = "analysis_template", summary = "启停分析模板")
    public ApiResponse<Void> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusUpdateRequest request
    ) {
        analysisTemplateApplicationService.updateStatus(id, request.status());
        return ApiResponse.ok();
    }

    @PatchMapping("/{id}/default")
    @OperationAudit(module = "analysis_template", action = "set_default", targetType = "analysis_template", summary = "设为默认分析模板")
    public ApiResponse<AnalysisTemplateResponse> setDefault(@PathVariable Long id) {
        return ApiResponse.ok(analysisTemplateApplicationService.setDefault(id));
    }
}
