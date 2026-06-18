# 安全检查清单（阶段 J-005）

本清单对应 `scripts/security-scan.sh`，建议在每次发布前执行一次。

## 1. 硬编码密钥扫描

- 扫描规则：API Key、AWS Access Key、Google API Key、Bearer Token、Spring `@Value` 中的硬编码等
- 排除目录：`.git`、`target`、`node_modules`、`dist`
- 排除文件：`.env.example`、`docs/`、测试用例中的占位符
- 通过条件：无匹配项

## 2. 接口鉴权

- 后台接口（`/admin/**`）必须经 `JwtAuthenticationFilter` + `SecurityConfig` 的 `AuthorizationDecision` 校验
- `SecurityConfig.java` 中 `/admin/auth/login`、`/api/**`、`/actuator/health`、`/v3/api-docs/**`、`/swagger-ui/**` 在 allow-list，其余受保护
- 所有后台 controller 的写入操作应使用 `@OperationAudit` 记录审计

## 3. API Key 存储

- 所有 AI Provider / Search Provider / Data Source 的 API Key 必须使用 `SecretCryptoService` 加密入库
- 前端响应只返回 `apiKeyMasked`，不返回明文

## 4. 权限边界

- 后台接口路径必须能在 `admin_permission.api_pattern` 找到匹配规则
- 新增后台接口时同步在 `V??__*.sql` 增加权限与默认角色绑定

## 5. 合规内容

- 报告/页面文案不允许出现：必中、稳赚、包赔、重仓、梭哈、无脑买、稳胆、一定赢、一定中
- `ComplianceGuard.review()` 校验；超出由人工二次确认（`ai_analysis_report.human_confirmed`）

## 6. 依赖漏洞

- 建议在 CI 中追加 `OWASP dependency-check` 扫描
- 当前未启用；下个阶段补齐

## 7. 限流

- 登录、报告生成、采集任务手动触发、CSV 导出受 `RateLimitFilter` 限流
- 触发规则详见 `docs/phase-j-plan.md` J-P7