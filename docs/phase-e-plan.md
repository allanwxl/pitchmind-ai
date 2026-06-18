# 阶段 E：AI 分析增强规划

本文档承接 `docs/next-task-breakdown.md` 中的阶段 E，目标是把 AI 报告从"可生成"升级到"稳定、可控、可复盘、可观察"。

## 1. 阶段目标

阶段 E 围绕"分析可模板化、输出可结构化、调用可路由、失败可重试、合规可审计、报告可定时、上下文可丰富"展开，重点交付：

- 报告结构化：AI 输出必须落到 JSON，含主胜/平/客胜、比分、风险、推荐方向、依据列表、关键变量。
- 失败可控：调用失败可重试，解析失败可重试，限流/超时可被识别。
- 多模型路由：按优先级、近期失败次数选择 provider，禁用的自动降级。
- 成本可统计：按 provider、agent、日期统计 Token、估算成本。
- 合规可审计：内容敏感词库 + AI 二次审核 + 人工确认链路。
- 自动化：开赛前 N 小时自动生成草稿。

## 2. 当前状态

| 编号 | 状态 | 说明 |
| --- | --- | --- |
| E-001 | 已完成 | `PromptTemplateEngine` 支持 `${var}` 变量、默认模板、版本号，模板来源为 `analysis_template` |
| E-002 | 已完成 | `ai_analysis_report` 增强 `structured_json`、`prediction_direction`、`recommendation`、`key_factors` 字段；`StructuredReportParser` 解析 AI 输出 JSON |
| E-003 | 已完成 | `StructuredReportParser` 解析失败时抛可重试异常，AiWorkflowExecutor 捕获后重试并落错误 |
| E-004 | 已完成 | `AiProviderRouter` 按优先级、近期失败次数选择 provider，禁用自动降级 |
| E-005 | 已完成 | `AiWorkflowExecutor` 增加指数退避（1s/3s/9s），区分可重试与不可重试错误（业务校验/超时/限流） |
| E-006 | 已完成 | `ai_call_log` 增加 `model_name`、`unit_price`、`estimated_cost`；摘要按 provider/agent/date 分组统计成本 |
| E-007 | 已完成 | `ComplianceGuard` 升级：敏感词库、正则规则、AI 二次审核占位、人工确认字段；`ai_analysis_report` 增加 `compliance_detail_json`、`human_confirmed` |
| E-008 | 已完成 | `ReportScheduler` 扫描未生成报告且 match_time 距今 < N 小时的比赛，自动生成草稿 |
| E-009 | 已完成 | 报告状态机扩展 `pending_review`，增加 `reject_reason` 字段；后台报告页面可填写驳回原因 |
| E-010 | 暂未实现 | 智能体投票机制阶段 E 暂以现有"多智能体 + 综合智能体"工作流占位，待 E-002 落地后可在后续阶段升级 |
| E-011 | 已完成 | `MatchContextBuilder` 在 Prompt 上下文加入 match_news 情绪、影响级别，player_injury 状态和影响 |
| E-012 | 已完成 | `MatchContextBuilder` 在 Prompt 上下文加入赔率波动幅度、盘口变化方向、变化来源并标记风险 |

## 3. 实施包划分

### 3.1 E-P1：Prompt 模板引擎

落地任务：E-001。

业务价值：

- 把 system_prompt / user_prompt_template 的拼装逻辑从代码中抽出，由数据库驱动。
- 复用 `analysis_template`（阶段 B 已落地），为后续 E 阶段提供统一入口。

实现：

- `PromptTemplateEngine` 暴露 `render(template, variables)`，支持 `${var}` 占位符。
- `AnalysisTemplatePromptSource` 从 `analysis_template` 中按 `templateType=system/prompt`、`scene=match_report/review` 选默认模板。
- `AiWorkflowExecutor` 在生成 systemPrompt / userPrompt 时优先使用模板源；未命中时回退到 agent 字段。

### 3.2 E-P2：报告结构化 JSON

落地任务：E-002、E-003。

业务价值：

- 后续 F 阶段命中率统计、报告对比、可视化都依赖结构化字段。
- 让 AI 输出从"段落文本"升级为"段落 + 结构化数据"。

`ai_analysis_report` 表补充字段：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| structured_json | LONGTEXT | 解析后的 JSON 内容（主胜/平/客胜、比分、风险、依据、推荐） |
| prediction_direction | VARCHAR(16) | home_win / draw / away_win |
| recommendation | VARCHAR(64) | 主队不败/客队不败/冷门提醒/平局考虑 |
| key_factors | TEXT | 关键依据列表（来自 AI 输出的"依据"数组） |
| reject_reason | VARCHAR(255) | 驳回原因 |
| compliance_detail_json | LONGTEXT | 合规详情 JSON |
| human_confirmed | TINYINT | 是否人工确认合规 |

`StructuredReportParser` 逻辑：

1. 优先尝试 `JsonNode` 直接解析。
2. 失败时尝试从 Markdown ```json 代码块中提取。
3. 字段缺失兜底：缺概率用 `0`；缺风险用 `medium`；缺推荐用 `需结合比赛走势`。
4. 仍无法解析时抛 `ReportParseException`（可重试）。

### 3.3 E-P3：多模型路由与失败重试

落地任务：E-004、E-005。

实现：

- `AiProviderRouter` 维护 provider 列表：按 `priority asc, id asc` 排序；最近 5 分钟失败 > 3 次的降级到队尾；status != 1 排除。
- `AiWorkflowExecutor` 在调用前通过 router 选 provider；单次调用失败时如果 `isRetriable()` 则走重试，否则抛出业务异常。

可重试错误分类：

| 类型 | 描述 | 是否可重试 |
| --- | --- | --- |
| 401/403 | 鉴权失败 | 否 |
| 429 | 限流 | 是 |
| 5xx | 服务端错误 | 是 |
| 超时 | 连接/读取超时 | 是 |
| 解析失败 | JSON 解析错误 | 是 |
| 其他 | 其他 | 否 |

### 3.4 E-P4：Token 成本统计

落地任务：E-006。

`ai_call_log` 表补充字段：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| model_name | VARCHAR(128) | 调用的模型名快照 |
| unit_price | DECIMAL(10,6) | 当时使用的单价（每 1K Token） |
| estimated_cost | DECIMAL(10,4) | 估算成本 |

`AiCallLogApplicationService.summary` 扩展按 provider、agent、date 维度输出成本。

### 3.5 E-P5：合规增强

落地任务：E-007。

实现：

- `ComplianceGuard` 升级：
  - `BANNED_TERMS` 改为可配置（默认保持原值）。
  - 新增 `RED_FLAG_PATTERNS`，对诱导性话术做正则匹配。
  - 新增 `ai_review(content)` 二次审核入口，MVP 阶段为占位实现，可由后续 AI 校验调用替换。
  - 返回 `ComplianceResult` 对象，包含 `passed`、命中词、命中的正则、ai_review 标记。
- `ai_analysis_report.compliance_detail_json` 记录命中详情。
- `human_confirmed` 字段允许运营在发布前显式确认。

### 3.6 E-P6：报告自动生成

落地任务：E-008。

实现：

- `ReportScheduler`：每 5 分钟扫描一次未来 N 小时内开赛、未生成草稿的比赛，自动生成报告。
- 配置项：`platform.report.auto-generate-hours`（默认 6 小时）。
- 与 `CrawlerScheduler` 同样的"扫描 + 调度"模式。

### 3.7 E-P7：报告审核队列

落地任务：E-009。

状态机：

```
draft → pending_review → published
              │
              └────→ rejected
```

实现：

- `ReportStatus` 增 `PENDING_REVIEW`、`REJECTED`。
- `ai_analysis_report.reject_reason` 字段。
- 后台报告页支持"送审"、"发布"、"驳回（需填原因）"操作。

### 3.8 E-P8：上下文丰富

落地任务：E-011、E-012。

实现：

- `MatchContextBuilder` 在生成 Prompt 上下文时合并：
  - 比赛基本信息（来自 `football_match`）
  - 赔率历史（来自 `match_odds`，含最近一次的方向变化）
  - 联赛、球队、新闻（来自 `match_news`，取最近 10 条并按 sentiment/impactLevel 标记）
  - 伤停（来自 `player_injury`，按 impactLevel 排序）
  - 赔率波动摘要：计算最近一次与首次赔率变化率，超过阈值（如 > 15%）标记为异常

## 4. 阶段 E 总体验收清单

- `ai_analysis_report` 表新增字段迁移成功。
- `ai_call_log` 表新增字段迁移成功。
- AI 报告生成时落 `structured_json` 且 `prediction_direction` 命中。
- 调用失败、解析失败可被自动重试并落错误原因。
- AI 调用日志展示模型名和估算成本。
- 后台报告页可"送审"、可"驳回并填原因"。
- ReportScheduler 在开赛前 N 小时自动生成草稿。
- Prompt 上下文包含新闻、伤停、赔率波动。
- `mvn -q -f backend/pom.xml -DskipTests package` 通过。
- `cd frontend && npm run build` 通过。
