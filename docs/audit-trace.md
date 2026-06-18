# 阶段 J-008 审计与追踪说明

## TraceId 全链路

- `platform-common/trace/TraceContext` 保存当前线程的 TraceId
- `TraceIdFilter` 入口读取 `X-Trace-Id`，无则生成 UUID；写入 `TraceContext` 与 SLF4J MDC（`traceId`）
- `ApiResponse.traceId` 返回给前端；前端拦截器在 `api.ts` 不消费，但日志里能查到对应 traceId
- `logging.pattern.level: "%5p [traceId:%X{traceId:-}]"` 已配置

## 业务日志 MDC（LogContext）

`platform-common/audit/LogContext` 提供：

- `USER_ID`、`ROLE`、`MATCH_ID`、`AGENT_ID`、`REPORT_ID`、`JOB_CODE`

`OperationAuditAspect` 在 `@OperationAudit` 切面进入时把 `userId/role` 写入 MDC，退出时清理。其他业务链路可以按需调用 `LogContext.put/remove`：

```java
LogContext.put(LogContext.MATCH_ID, matchId);
try {
    // 业务逻辑
} finally {
    LogContext.remove(LogContext.MATCH_ID);
}
```

## 操作审计

- `@OperationAudit(module=..., action=..., targetType=..., summary=...)`
- `OperationAuditAspect` 在执行前后写 `operation_log`
- 表索引：`idx_operation_log_module_action_created`、`idx_operation_log_operator_created`、`idx_operation_log_target`

## 自检

- 后台接口响应中应能取到 `traceId`
- 后台日志应包含 `[traceId:...]`
- 操作日志页面应能反查同一 traceId 的多条日志