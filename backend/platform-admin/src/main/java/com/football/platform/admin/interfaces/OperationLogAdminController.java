package com.football.platform.admin.interfaces;

import com.football.platform.common.web.ApiResponse;
import com.football.platform.common.web.PageResult;
import com.football.platform.system.application.OperationLogApplicationService;
import com.football.platform.system.interfaces.dto.OperationLogResponse;
import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/logs/operations")
public class OperationLogAdminController {

    private final OperationLogApplicationService operationLogApplicationService;

    public OperationLogAdminController(OperationLogApplicationService operationLogApplicationService) {
        this.operationLogApplicationService = operationLogApplicationService;
    }

    @GetMapping
    public ApiResponse<PageResult<OperationLogResponse>> page(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "20") long pageSize,
            @RequestParam(required = false) String module,
            @RequestParam(required = false) String action,
            @RequestParam(required = false) Long operatorId,
            @RequestParam(required = false) Integer success,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime
    ) {
        return ApiResponse.ok(operationLogApplicationService.page(
                page,
                pageSize,
                module,
                action,
                operatorId,
                success,
                startTime,
                endTime
        ));
    }

    @GetMapping("/{id}")
    public ApiResponse<OperationLogResponse> get(@PathVariable Long id) {
        return ApiResponse.ok(operationLogApplicationService.get(id));
    }
}
