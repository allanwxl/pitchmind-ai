package com.football.platform.admin.interfaces;

import com.football.platform.admin.audit.OperationAudit;
import com.football.platform.common.web.ApiResponse;
import com.football.platform.system.application.AiProviderApplicationService;
import com.football.platform.system.application.ProviderConnectionTestApplicationService;
import com.football.platform.system.interfaces.dto.AiProviderRequest;
import com.football.platform.system.interfaces.dto.AiProviderResponse;
import com.football.platform.system.interfaces.dto.ConnectionTestResponse;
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
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/ai/providers")
public class AiProviderAdminController {

    private final AiProviderApplicationService aiProviderApplicationService;
    private final ProviderConnectionTestApplicationService providerConnectionTestApplicationService;

    public AiProviderAdminController(
            AiProviderApplicationService aiProviderApplicationService,
            ProviderConnectionTestApplicationService providerConnectionTestApplicationService
    ) {
        this.aiProviderApplicationService = aiProviderApplicationService;
        this.providerConnectionTestApplicationService = providerConnectionTestApplicationService;
    }

    @GetMapping
    public ApiResponse<List<AiProviderResponse>> list() {
        return ApiResponse.ok(aiProviderApplicationService.list());
    }

    @PostMapping
    @OperationAudit(module = "ai_provider", action = "create", targetType = "ai_provider", summary = "新增 AI 服务商")
    public ApiResponse<AiProviderResponse> create(@Valid @RequestBody AiProviderRequest request) {
        return ApiResponse.ok(aiProviderApplicationService.create(request));
    }

    @PutMapping("/{id}")
    @OperationAudit(module = "ai_provider", action = "update", targetType = "ai_provider", summary = "修改 AI 服务商")
    public ApiResponse<AiProviderResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody AiProviderRequest request
    ) {
        return ApiResponse.ok(aiProviderApplicationService.update(id, request));
    }

    @PatchMapping("/{id}/status")
    @OperationAudit(module = "ai_provider", action = "status", targetType = "ai_provider", summary = "启停 AI 服务商")
    public ApiResponse<Void> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusUpdateRequest request
    ) {
        aiProviderApplicationService.updateStatus(id, request.status());
        return ApiResponse.ok();
    }

    @PostMapping("/{id}/test")
    @OperationAudit(module = "ai_provider", action = "test_connection", targetType = "ai_provider", summary = "测试 AI 服务商连通性")
    public ApiResponse<ConnectionTestResponse> testConnection(@PathVariable Long id) {
        return ApiResponse.ok(providerConnectionTestApplicationService.testAiProvider(id));
    }
}
