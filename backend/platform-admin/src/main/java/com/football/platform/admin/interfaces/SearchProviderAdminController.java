package com.football.platform.admin.interfaces;

import com.football.platform.admin.audit.OperationAudit;
import com.football.platform.common.web.ApiResponse;
import com.football.platform.system.application.ProviderConnectionTestApplicationService;
import com.football.platform.system.application.SearchProviderApplicationService;
import com.football.platform.system.interfaces.dto.ConnectionTestResponse;
import com.football.platform.system.interfaces.dto.SearchProviderRequest;
import com.football.platform.system.interfaces.dto.SearchProviderResponse;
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
@RequestMapping("/admin/search/providers")
public class SearchProviderAdminController {

    private final SearchProviderApplicationService searchProviderApplicationService;
    private final ProviderConnectionTestApplicationService providerConnectionTestApplicationService;

    public SearchProviderAdminController(
            SearchProviderApplicationService searchProviderApplicationService,
            ProviderConnectionTestApplicationService providerConnectionTestApplicationService
    ) {
        this.searchProviderApplicationService = searchProviderApplicationService;
        this.providerConnectionTestApplicationService = providerConnectionTestApplicationService;
    }

    @GetMapping
    public ApiResponse<List<SearchProviderResponse>> list() {
        return ApiResponse.ok(searchProviderApplicationService.list());
    }

    @PostMapping
    @OperationAudit(module = "search_provider", action = "create", targetType = "search_provider", summary = "新增搜索服务商")
    public ApiResponse<SearchProviderResponse> create(@Valid @RequestBody SearchProviderRequest request) {
        return ApiResponse.ok(searchProviderApplicationService.create(request));
    }

    @PutMapping("/{id}")
    @OperationAudit(module = "search_provider", action = "update", targetType = "search_provider", summary = "修改搜索服务商")
    public ApiResponse<SearchProviderResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody SearchProviderRequest request
    ) {
        return ApiResponse.ok(searchProviderApplicationService.update(id, request));
    }

    @PatchMapping("/{id}/status")
    @OperationAudit(module = "search_provider", action = "status", targetType = "search_provider", summary = "启停搜索服务商")
    public ApiResponse<Void> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusUpdateRequest request
    ) {
        searchProviderApplicationService.updateStatus(id, request.status());
        return ApiResponse.ok();
    }

    @PostMapping("/{id}/test")
    @OperationAudit(module = "search_provider", action = "test_connection", targetType = "search_provider", summary = "测试搜索服务商连通性")
    public ApiResponse<ConnectionTestResponse> testConnection(@PathVariable Long id) {
        return ApiResponse.ok(providerConnectionTestApplicationService.testSearchProvider(id));
    }
}
