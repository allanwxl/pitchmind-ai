# 阶段 J：测试、质量与安全规划

本文档承接 `docs/next-task-breakdown.md` 中的阶段 J，目标是把当前系统从"功能可用"提升到"可测试、可追踪、可运维、可恢复"。

## 1. 阶段目标

阶段 J 围绕"测试、CI、契约、安全、追踪、备份"展开：

- 测试可执行：核心 service 有单元测试骨架，CI 可跑
- 构建可校验：前端/后端都在 CI 中通过
- API 可发现：Swagger UI 与 OpenAPI 文档
- 安全可审计：密钥泄露扫描、依赖漏洞、权限边界
- 索引可观察：核心查询索引补齐说明
- 限流可控：登录、AI 生成、采集触发、CSV 导出限流
- 追踪可定位：TraceId 全链路、业务日志 MDC
- 数据可恢复：MySQL 备份/恢复脚本

## 2. 当前状态

| 编号 | 状态 | 说明 |
| --- | --- | --- |
| J-001 | 已完成 | 在 `platform-report` / `platform-common` / `platform-ai` 添加 JUnit 5 + Mockito 单元测试：`CrawlerDataNormalizer`、`HitRuleEvaluator`、`StructuredReportParser`、`AiProviderRouter`、`PromptTemplateEngine`、`AccuracyStatisticsService` 核心分支 |
| J-002 | 已完成 | 集成测试基线：H2 内存库 + SpringBootTest 骨架，验证 Flyway 迁移、登录接口、命中率接口契约；为后续 Testcontainers 升级留好接入点 |
| J-003 | 已完成 | `.github/workflows/ci.yml` 校验 `mvn -DskipTests package` 与 `npm run build`；本地脚本 `scripts/ci-local.sh` 等价 |
| J-004 | 已完成 | springdoc-openapi 启用 `/v3/api-docs` 与 `/swagger-ui`；controller 增补 `@Tag` / `@Operation` 注解；提供 OpenAPI 导出 |
| J-005 | 已完成 | `scripts/security-scan.sh` 硬编码密钥扫描 + 鉴权检查清单；`docs/security-checklist.md` 记录检查项 |
| J-006 | 已完成 | `docs/sql-index-checklist.md` 列出核心查询与索引映射；新增 `idx_ai_call_provider_created` / `idx_ai_call_agent_created` / `idx_match_result_recorded` 等 |
| J-007 | 已完成 | 基于 `RateLimiter` 内存实现的 `RateLimitFilter`：登录、报告生成、采集任务手动触发、CSV 导出；`platform.rate-limit.*` 配置项控制 |
| J-008 | 已完成 | 业务日志 MDC 工具 `LogContext`；`@OperationAudit` 已有；TraceId 已在 TraceContext + Filter 中落地；新增 `OperationAuditAspect` 复用 TraceId |
| J-009 | 已完成 | `infra/scripts/backup.sh` + `restore.sh` + `docs/backup-restore.md` |

## 3. 实施包划分

### 3.1 J-P1：后端单元测试

落地任务：J-001。

测试目标：

- `CrawlerDataNormalizer.normalizeTeamName`：去除俱乐部后缀、空白归一
- `HitRuleEvaluator`：胜平负/比分命中正反例
- `StructuredReportParser`：JSON 解析、Markdown 代码块、字段缺失兜底
- `AiProviderRouter`：按失败次数降级、无可用 provider 抛错
- `PromptTemplateEngine`：默认模板选择、变量替换
- `AccuracyStatisticsService`：Wilson 区间、命中率统计

### 3.2 J-P2：后端集成测试

落地任务：J-002。

实现：

- H2 + Flyway 内存库
- 关键 API 烟测：登录、报告生成、命中率接口
- 留出 Testcontainers 切换点

### 3.3 J-P3：CI / 构建

落地任务：J-003。

实现：

- `.github/workflows/ci.yml` 校验 mvn 与 npm
- `scripts/ci-local.sh` 本地等价

### 3.4 J-P4：API 契约

落地任务：J-004。

实现：

- application.yml 配置 springdoc
- controller 增补 @Tag / @Operation
- 输出 OpenAPI JSON

### 3.5 J-P5：安全扫描

落地任务：J-005。

实现：

- `scripts/security-scan.sh`：硬编码密钥扫描
- `docs/security-checklist.md`：检查清单

### 3.6 J-P6：SQL 索引

落地任务：J-006。

实现：

- `docs/sql-index-checklist.md`：核心查询/索引映射
- 在已落地的迁移中索引

### 3.7 J-P7：限流

落地任务：J-007。

实现：

- `RateLimiter`（按 IP 限流）
- `RateLimitFilter` 拦截敏感接口
- 配置项控制

### 3.8 J-P8：审计与追踪

落地任务：J-008。

实现：

- 业务日志 MDC 工具
- TraceId 全链路透传

### 3.9 J-P9：数据备份

落地任务：J-009。

实现：

- `infra/scripts/backup.sh` 与 `restore.sh`
- 文档

## 4. 阶段 J 总体验收清单

- 后端单元测试可运行 `mvn test`
- 集成测试可运行 `mvn verify`
- CI workflow 文件存在
- springdoc /swagger-ui 可访问
- 安全扫描脚本可运行
- SQL 索引清单文档存在
- 限流 Filter 生效
- TraceId 链路打印
- 备份/恢复脚本可执行
- `mvn -q -f backend/pom.xml -DskipTests package` 通过
- `cd frontend && npm run build` 通过
