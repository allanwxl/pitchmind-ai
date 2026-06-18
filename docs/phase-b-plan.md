# 阶段 B：管理后台运营能力增强规划

本文档承接 `docs/next-task-breakdown.md` 中的阶段 B，目标是把后台从“可录入和发布”升级为“可运营、可审计、可控权、可排障”的管理控制台。

## 1. 阶段目标

阶段 B 需要补齐五类后台基础能力：

- 配置可模板化：分析模板用于沉淀报告结构、Prompt 片段和合规规则。
- 操作可追踪：关键配置、报告审核、登录和密钥变更进入操作日志。
- 调用可排障：AI 调用日志页面展示耗时、Token、错误和关联比赛。
- 服务可检测：AI Provider、Search Provider 支持连通性测试。
- 权限可分级：引入 RBAC，区分超级管理员、运营、审核、只读等角色。

## 2. 当前状态

已完成：

| 编号 | 状态 | 说明 |
| --- | --- | --- |
| B-001 | 已完成 | `data_source` 表已落地 |
| B-002 | 已完成 | `/admin/data-sources` 接口已落地 |
| B-003 | 已完成 | 后台数据源页面已落地 |
| B-004 | 已完成 | `analysis_template` 表已落地 |
| B-005 | 已完成 | 分析模板接口和后台页面已落地 |
| B-006 | 已完成 | `operation_log` 表已落地 |
| B-007 | 已完成 | 已通过 `@OperationAudit` 注解和 AOP 记录关键后台操作 |
| B-008 | 已完成 | 操作日志接口和后台页面已落地 |
| B-009 | 已完成 | AI 调用日志接口、摘要统计和后台页面已落地 |
| B-010 | 已完成 | AI Provider、Search Provider、Data Source 连通性测试已落地 |
| B-011 | 已完成 | 服务商和数据源已记录 `key_rotated_at`，更新密钥时自动刷新轮换时间 |
| B-012 | 已完成 | RBAC 表、默认角色、默认权限和超级管理员绑定已落地 |
| B-013 | 已完成 | RBAC 后端接口、当前用户菜单权限和 `/admin/**` 接口权限匹配已接入 |
| B-014 | 已完成 | 后台权限管理页面已落地，支持管理员、角色、权限维护 |

## 3. 实施包划分

### 3.1 B-P1：分析模板管理

覆盖任务：B-004、B-005。

业务价值：

- 将报告章节、Prompt 片段、合规提示从代码中抽出。
- 后续 E 阶段 Prompt 模板引擎、结构化 JSON 输出可以直接复用。
- 管理员可以按赛事类型或分析场景维护模板。

建议表：`analysis_template`

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | bigint | 主键 |
| name | varchar(64) | 模板名称 |
| template_type | varchar(32) | report/prompt/compliance/system |
| scene | varchar(64) | 使用场景，如 pre_match、live、review |
| title | varchar(128) | 展示标题 |
| content | longtext | 模板正文，支持变量占位 |
| variables_json | text | 可用变量定义 |
| output_format | varchar(32) | markdown/json |
| version | int | 模板版本 |
| default_flag | tinyint | 是否默认模板 |
| status | tinyint | 是否启用 |
| remark | varchar(255) | 备注 |
| created_at/updated_at/deleted | - | 通用字段 |

后端接口：

| 接口 | 方法 | 说明 |
| --- | --- | --- |
| `/admin/analysis/templates` | GET | 模板列表，支持类型和状态筛选 |
| `/admin/analysis/templates` | POST | 新增模板 |
| `/admin/analysis/templates/{id}` | PUT | 修改模板 |
| `/admin/analysis/templates/{id}/status` | PATCH | 启停模板 |
| `/admin/analysis/templates/{id}/default` | PATCH | 设为默认模板 |

前端页面：

- 路由：`/admin/analysis-templates`
- 列表字段：名称、类型、场景、版本、默认、状态、更新时间。
- 表单字段：名称、类型、场景、标题、正文、变量 JSON、输出格式、默认状态、备注。
- 交互要求：正文使用大文本区域；变量 JSON 做前端 JSON 校验；默认模板以标签突出。

验收标准：

- 可以创建、编辑、启停模板。
- 同一类型和场景只允许一个默认启用模板。
- 模板正文可以保存较长 Prompt。
- 前端能校验变量 JSON 格式错误。

### 3.2 B-P2：操作日志与审计

覆盖任务：B-006、B-007、B-008、B-011。

业务价值：

- 追踪管理员的关键操作，尤其是报告发布、配置变更和密钥轮换。
- 为后续安全审计、问题复盘、运营追责打基础。

建议表：`operation_log`

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | bigint | 主键 |
| operator_id | bigint | 操作人 ID |
| operator_name | varchar(64) | 操作人名称快照 |
| module | varchar(64) | 模块，如 ai_provider、report |
| action | varchar(64) | 操作类型，如 create、update、publish、rotate_key |
| target_type | varchar(64) | 目标类型 |
| target_id | bigint | 目标 ID |
| summary | varchar(255) | 操作摘要 |
| before_json | longtext | 变更前快照，敏感字段脱敏 |
| after_json | longtext | 变更后快照，敏感字段脱敏 |
| ip_address | varchar(64) | 请求 IP |
| user_agent | varchar(255) | User-Agent |
| trace_id | varchar(128) | 请求 TraceId |
| success | tinyint | 是否成功 |
| error_message | text | 失败原因 |
| created_at | datetime | 创建时间 |

建议补充字段：

- `ai_provider`、`search_provider`、`data_source` 增加 `key_rotated_at`，用于密钥轮换展示。
- 如需要更完整审计，可再增加 `key_version`，但 MVP 可暂缓。

后端设计：

- 在 `platform-system` 增加 `OperationLog`、Mapper、Service。
- 在 `platform-common` 或 `platform-system` 增加 `@OperationAudit` 注解。
- 使用 Spring AOP 包装关键管理端方法。
- 当前登录管理员从 SecurityContext 获取。
- 敏感字段统一通过脱敏工具处理，不记录明文 API Key。

建议先记录的操作：

| 模块 | 操作 |
| --- | --- |
| auth | login_success、login_failed |
| ai_provider | create、update、status、rotate_key、test_connection |
| search_provider | create、update、status、rotate_key、test_connection |
| data_source | create、update、status、rotate_key |
| ai_agent | create、update、status |
| report | generate、publish、reject |
| analysis_template | create、update、status、set_default |
| rbac | user_role_update、role_permission_update |

后端接口：

| 接口 | 方法 | 说明 |
| --- | --- | --- |
| `/admin/logs/operations` | GET | 操作日志分页列表 |
| `/admin/logs/operations/{id}` | GET | 日志详情 |

前端页面：

- 路由：`/admin/operation-logs`
- 筛选：模块、操作类型、操作人、成功状态、时间范围。
- 列表字段：时间、操作人、模块、动作、对象、摘要、状态、TraceId。
- 详情弹窗：展示 before/after JSON、IP、User-Agent、失败原因。

验收标准：

- 发布/驳回报告、服务商配置变更、密钥更新均能产生日志。
- 日志分页和筛选可用。
- 日志中不出现明文 API Key。

### 3.3 B-P3：AI 调用日志页面

覆盖任务：B-009。

业务价值：

- 让运营和开发快速定位 AI 生成失败、慢调用、Token 消耗异常。
- 为后续 Token 成本统计和多模型路由策略提供入口。

现有表：`ai_call_log`

建议补充：

- MVP 页面可先直接读取已有字段。
- 后续 E 阶段再考虑增加 `model_name`、`provider_name_snapshot`、`cost_estimated`、`request_excerpt`。

后端接口：

| 接口 | 方法 | 说明 |
| --- | --- | --- |
| `/admin/logs/ai-calls` | GET | AI 调用日志分页列表 |
| `/admin/logs/ai-calls/{id}` | GET | 调用日志详情 |
| `/admin/logs/ai-calls/summary` | GET | Token、失败率、平均耗时摘要 |

前端页面：

- 路由：`/admin/ai-call-logs`
- 顶部指标：调用次数、成功率、平均耗时、Token 总量。
- 筛选：服务商、智能体、比赛 ID、成功状态、时间范围。
- 列表字段：时间、服务商、智能体、比赛、耗时、Token、成功状态、错误摘要。

验收标准：

- 可以分页查看 AI 调用记录。
- 失败调用可快速看到错误原因。
- 能按时间范围统计 Token 和失败率。

### 3.4 B-P4：服务商连通性测试与密钥轮换

覆盖任务：B-010、B-011。

业务价值：

- 配置后立即确认 AI/Search Provider 是否可用。
- 密钥更新留下审计记录，降低误配风险。

后端接口：

| 接口 | 方法 | 说明 |
| --- | --- | --- |
| `/admin/ai/providers/{id}/test` | POST | 测试 AI 服务商连通性 |
| `/admin/search/providers/{id}/test` | POST | 测试搜索服务商连通性 |
| `/admin/data-sources/{id}/test` | POST | 预留数据源连通性测试 |

测试结果结构：

```json
{
  "success": true,
  "latencyMs": 680,
  "message": "ok",
  "checkedAt": "2026-06-17T12:00:00",
  "traceId": "request-trace-id"
}
```

实现建议：

- AI Provider：用最小 token 的健康提示词调用 OpenAI Compatible `/chat/completions`。
- Search Provider：优先做轻量查询，如 `football test`，并限制返回条数。
- Data Source：MVP 只做 HTTP HEAD/GET 可达性验证；复杂字段映射留给 D 阶段。
- 所有测试都设置短超时，避免阻塞后台。
- 测试接口也写入 `operation_log`。

前端交互：

- AI 服务商和搜索服务商列表增加“测试”按钮。
- 测试结果以弹窗或行内提示展示成功、耗时、错误原因。
- API Key 字段更新时识别为密钥轮换，并提示“保存后将记录轮换日志”。

验收标准：

- 启用中的 AI/Search Provider 可以发起连通性测试。
- 测试失败不影响已有配置。
- 密钥更新后 `key_rotated_at` 更新，且产生操作日志。

### 3.5 B-P5：RBAC 权限体系

覆盖任务：B-012、B-013、B-014。

业务价值：

- 将后台权限从“登录即可操作”升级到“按角色控制菜单和接口”。
- 支持运营、审核、只读、超级管理员等不同岗位。

建议表：

#### admin_role

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | bigint | 主键 |
| role_code | varchar(64) | 角色编码，如 super_admin |
| role_name | varchar(64) | 角色名称 |
| description | varchar(255) | 描述 |
| status | tinyint | 是否启用 |
| created_at/updated_at/deleted | - | 通用字段 |

#### admin_permission

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | bigint | 主键 |
| permission_code | varchar(128) | 权限编码 |
| permission_name | varchar(64) | 权限名称 |
| permission_type | varchar(32) | menu/api/action |
| parent_id | bigint | 父权限 ID |
| route_path | varchar(128) | 前端路由 |
| api_pattern | varchar(255) | 后端接口匹配 |
| sort_order | int | 排序 |
| status | tinyint | 是否启用 |

#### admin_user_role

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | bigint | 主键 |
| user_id | bigint | 管理员 ID |
| role_id | bigint | 角色 ID |

#### admin_role_permission

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | bigint | 主键 |
| role_id | bigint | 角色 ID |
| permission_id | bigint | 权限 ID |

默认角色：

| 角色 | 权限范围 |
| --- | --- |
| super_admin | 全部权限 |
| operator | 比赛、赔率、数据源、新闻、模板维护 |
| reviewer | 报告生成、审核、发布、驳回 |
| auditor | 日志、调用记录、只读配置 |
| readonly | 只读后台 |

权限编码建议：

| 编码 | 说明 |
| --- | --- |
| dashboard:view | 查看总览 |
| provider:ai:manage | 管理 AI 服务商 |
| provider:search:manage | 管理搜索服务商 |
| datasource:manage | 管理数据源 |
| agent:manage | 管理智能体 |
| template:manage | 管理分析模板 |
| match:manage | 管理比赛 |
| report:generate | 生成报告 |
| report:review | 审核报告 |
| log:view | 查看日志 |
| rbac:manage | 管理用户、角色、权限 |

后端接入：

- 登录后 JWT 中可保留 userId；权限从数据库加载并缓存到 Redis 或本地短缓存。
- Spring Security 增加权限校验入口。
- 可先使用方法级注解，如 `@PreAuthorize("hasAuthority('report:review')")`。
- 菜单权限接口返回当前用户可见菜单和动作权限。

后端接口：

| 接口 | 方法 | 说明 |
| --- | --- | --- |
| `/admin/rbac/users` | GET | 管理员列表 |
| `/admin/rbac/users` | POST | 新增管理员 |
| `/admin/rbac/users/{id}` | PUT | 修改管理员 |
| `/admin/rbac/users/{id}/roles` | PUT | 分配角色 |
| `/admin/rbac/roles` | GET | 角色列表 |
| `/admin/rbac/roles` | POST | 新增角色 |
| `/admin/rbac/roles/{id}` | PUT | 修改角色 |
| `/admin/rbac/roles/{id}/permissions` | PUT | 分配权限 |
| `/admin/rbac/permissions` | GET | 权限树 |
| `/admin/auth/menus` | GET | 当前用户菜单和动作权限 |

前端页面：

- 路由：`/admin/rbac`
- Tab：管理员、角色、权限。
- 管理员页：账号、昵称、状态、角色。
- 角色页：角色编码、名称、状态、权限树。
- 权限页：权限树只读或半自动维护，MVP 可通过后端初始化。

验收标准：

- 超级管理员拥有全部功能。
- 只读角色无法提交新增、编辑、发布、删除类接口。
- 菜单能按权限隐藏。
- 未授权接口返回统一错误。

## 4. 推荐实施顺序

建议按以下顺序执行，减少返工：

| 顺序 | 任务 | 原因 |
| --- | --- | --- |
| 1 | B-004、B-005 分析模板 | 独立度高，且为 E 阶段 Prompt 引擎铺路 |
| 2 | B-006、B-007 操作日志基础 | 已完成，后续模板、测试、RBAC 变更都需要审计 |
| 3 | B-008、B-009 日志页面 | B-008 已完成，B-009 继续提升后台可观测性 |
| 4 | B-010、B-011 连通性和密钥轮换 | 已完成，依赖日志能力，配置体验提升明显 |
| 5 | B-012、B-013、B-014 RBAC | 已完成，角色权限与后台页面均已接入 |

## 5. 代码落点

后端：

| 能力 | 模块 | 包建议 |
| --- | --- | --- |
| 分析模板 | `platform-system` | `com.football.platform.system.*` |
| 操作日志 | `platform-system` + `platform-common` | 注解可放 common，实体和服务放 system |
| AI 调用日志查询 | `platform-ai` 或 `platform-system` | 优先在 `platform-ai` 暴露查询服务 |
| 服务商测试 | `platform-system` + `platform-ai` | 配置读取在 system，AI 测试复用 ai adapter |
| RBAC | `platform-auth` | 账号、角色、权限、Security 接入 |
| 管理接口 | `platform-admin` | `com.football.platform.admin.interfaces` |

前端：

| 页面 | 路由 |
| --- | --- |
| 分析模板 | `/admin/analysis-templates` |
| 操作日志 | `/admin/operation-logs` |
| AI 调用日志 | `/admin/ai-call-logs` |
| 权限管理 | `/admin/rbac` |

## 6. 阶段 B 总体验收清单

- 后台能维护分析模板，并标记默认模板。
- 关键后台操作能写入操作日志。
- 操作日志页面可筛选、分页、查看详情。
- AI 调用日志页面可查看调用耗时、Token、错误信息。
- AI/Search Provider 可以执行连通性测试。
- 密钥更新有轮换时间和操作日志。
- RBAC 表、默认角色、默认权限初始化完成。
- 后台菜单和关键接口按权限控制。
- `mvn -q -f backend/pom.xml -DskipTests package` 通过。
- `cd frontend && npm run build` 通过。

## 7. 风险与约束

- RBAC 会影响所有 `/admin/**` 接口，必须分批接入，先做只读权限查询，再逐步加接口拦截。
- 操作日志不能记录明文 API Key、JWT、密码等敏感字段。
- 连通性测试会真实调用外部服务，必须设置短超时，并在前端明确展示失败原因。
- AI 调用日志如果未来记录 Prompt 原文，需要增加脱敏和访问权限控制。
- 阶段 B 不依赖 Docker 运行测试；当前可先以 Maven 构建和前端构建作为本地验收。
