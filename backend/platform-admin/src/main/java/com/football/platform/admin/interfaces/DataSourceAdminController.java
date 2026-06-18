package com.football.platform.admin.interfaces;

import com.football.platform.admin.audit.OperationAudit;
import com.football.platform.common.web.ApiResponse;
import com.football.platform.system.application.DataSourceApplicationService;
import com.football.platform.system.application.ProviderConnectionTestApplicationService;
import com.football.platform.system.interfaces.dto.ConnectionTestResponse;
import com.football.platform.system.interfaces.dto.DataSourceRequest;
import com.football.platform.system.interfaces.dto.DataSourceResponse;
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
@RequestMapping("/admin/data-sources")
public class DataSourceAdminController {

    private final DataSourceApplicationService dataSourceApplicationService;
    private final ProviderConnectionTestApplicationService providerConnectionTestApplicationService;

    public DataSourceAdminController(
            DataSourceApplicationService dataSourceApplicationService,
            ProviderConnectionTestApplicationService providerConnectionTestApplicationService
    ) {
        this.dataSourceApplicationService = dataSourceApplicationService;
        this.providerConnectionTestApplicationService = providerConnectionTestApplicationService;
    }

    @GetMapping
    public ApiResponse<List<DataSourceResponse>> list() {
        return ApiResponse.ok(dataSourceApplicationService.list());
    }

    @PostMapping
    @OperationAudit(module = "data_source", action = "create", targetType = "data_source", summary = "新增数据源")
    public ApiResponse<DataSourceResponse> create(@Valid @RequestBody DataSourceRequest request) {
        return ApiResponse.ok(dataSourceApplicationService.create(request));
    }

    @PutMapping("/{id}")
    @OperationAudit(module = "data_source", action = "update", targetType = "data_source", summary = "修改数据源")
    public ApiResponse<DataSourceResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody DataSourceRequest request
    ) {
        return ApiResponse.ok(dataSourceApplicationService.update(id, request));
    }

    @PatchMapping("/{id}/status")
    @OperationAudit(module = "data_source", action = "status", targetType = "data_source", summary = "启停数据源")
    public ApiResponse<Void> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusUpdateRequest request
    ) {
        dataSourceApplicationService.updateStatus(id, request.status());
        return ApiResponse.ok();
    }

    @PostMapping("/{id}/test")
    @OperationAudit(module = "data_source", action = "test_connection", targetType = "data_source", summary = "测试数据源连通性")
    public ApiResponse<ConnectionTestResponse> testConnection(@PathVariable Long id) {
        return ApiResponse.ok(providerConnectionTestApplicationService.testDataSource(id));
    }
}
