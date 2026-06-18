package com.football.platform.admin.interfaces;

import com.football.platform.admin.audit.OperationAudit;
import com.football.platform.common.web.ApiResponse;
import com.football.platform.system.application.AiAgentApplicationService;
import com.football.platform.system.interfaces.dto.AiAgentRequest;
import com.football.platform.system.interfaces.dto.AiAgentResponse;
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
@RequestMapping("/admin/agents")
public class AiAgentAdminController {

    private final AiAgentApplicationService aiAgentApplicationService;

    public AiAgentAdminController(AiAgentApplicationService aiAgentApplicationService) {
        this.aiAgentApplicationService = aiAgentApplicationService;
    }

    @GetMapping
    public ApiResponse<List<AiAgentResponse>> list() {
        return ApiResponse.ok(aiAgentApplicationService.list());
    }

    @PostMapping
    @OperationAudit(module = "ai_agent", action = "create", targetType = "ai_agent", summary = "新增智能体")
    public ApiResponse<AiAgentResponse> create(@Valid @RequestBody AiAgentRequest request) {
        return ApiResponse.ok(aiAgentApplicationService.create(request));
    }

    @PutMapping("/{id}")
    @OperationAudit(module = "ai_agent", action = "update", targetType = "ai_agent", summary = "修改智能体")
    public ApiResponse<AiAgentResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody AiAgentRequest request
    ) {
        return ApiResponse.ok(aiAgentApplicationService.update(id, request));
    }

    @PatchMapping("/{id}/status")
    @OperationAudit(module = "ai_agent", action = "status", targetType = "ai_agent", summary = "启停智能体")
    public ApiResponse<Void> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusUpdateRequest request
    ) {
        aiAgentApplicationService.updateStatus(id, request.status());
        return ApiResponse.ok();
    }
}
