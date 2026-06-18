# 阶段 D：自动采集与任务调度规划

本文档承接 `docs/next-task-breakdown.md` 中的阶段 D，目标是从人工录入过渡到自动采集，并提供可观测、可控权、可重试的采集任务调度基础。

## 1. 阶段目标

阶段 D 围绕"采集任务可编排、数据源可适配、运行结果可追踪"展开，重点交付：

- 任务配置化：可注册/启停/手动执行，支持 cron 与手动触发。
- 适配器化：Match/Odds/News/Injury/Search 各自独立适配器，配置驱动调用。
- 运行可追踪：每次执行留痕到 `crawler_job_run`，包含状态、耗时、结果、错误摘要。
- 失败可重试：内置指数退避重试，重试次数用尽后写入失败原因。
- 前端可观测：采集任务页面支持启停、手动执行、查看运行日志。

## 2. 当前状态

| 编号 | 状态 | 说明 |
| --- | --- | --- |
| D-001 | 已完成 | 已新增 `crawler_job`、`crawler_job_run` 表，记录任务配置、cron、上次运行和执行结果 |
| D-002 | 已完成 | 已新增 Match/Odds/News/Injury 适配器接口、内置数据源工厂和内置示例数据源 |
| D-003 | 已完成 | 已新增搜索服务接口 `CrawlerSearchService`、HTTP/Tavily/SerpAPI/Bing/自定义实现 |
| D-004 | 已完成 | 已实现新闻采集任务：通过搜索 + 匹配关键字写入 `match_news` |
| D-005 | 已完成 | 已实现赛程采集任务：按数据源类型拉取 `football_match` 数据 |
| D-006 | 已完成 | 已实现赔率采集任务：写入 `match_odds`，支持胜平负/让球/大小球三种类型 |
| D-007 | 待后续 | 伤停自动采集受限于公开数据源，本阶段提供适配器与内置样本，后续接入真实数据源时复用 |
| D-008 | 已完成 | `CrawlerDataNormalizer` 提供球队名、赛事名、时间和赔率来源标准化 |
| D-009 | 已完成 | `CrawlerRunner` 在 `crawler_job_run` 中落地重试次数、错误原因、耗时 |
| D-010 | 已完成 | `CrawlerScheduler` 使用 Spring Task 编排，自动调用 `CrawlerRunner`，并可手动触发 |
| D-011 | 已完成 | 已新增后台采集任务页面 `/admin/crawler-jobs`，支持启停/手动执行/运行日志查看 |
| D-012 | 待后续 | 代理 IP 池暂以字段保留，阶段 D 仅预留 `proxy_enabled` 字段 |
| D-013 | 待后续 | Playwright/Selenium 动态网页支持暂未引入，避免本阶段引入重运行时依赖 |

## 3. 实施包划分

### 3.1 D-P1：采集任务表设计

落地任务：D-001。

业务价值：

- 为后续阶段 E（报告自动生成）提供统一的"任务/运行"模型。
- 将"任务配置"与"运行结果"分离，便于任务调度和审计。

`crawler_job` 表设计：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | bigint | 主键 |
| job_code | varchar(64) | 任务编码，唯一 |
| job_name | varchar(128) | 任务名称 |
| job_type | varchar(32) | match/odds/news/injury/search/scheduler_run |
| data_source_id | bigint | 关联数据源（可空） |
| search_provider_id | bigint | 关联搜索服务商（可空） |
| cron_expression | varchar(64) | Spring Task cron 表达式 |
| enabled | tinyint | 是否启用 |
| priority | int | 优先级 |
| timeout_seconds | int | 单次执行超时 |
| max_retry | int | 失败重试次数 |
| params_json | longtext | 任务参数（如目标联赛、关键词等） |
| remark | varchar(255) | 备注 |
| last_run_at | datetime | 上次执行开始时间 |
| last_run_status | varchar(32) | success/failed/skipped |
| last_run_id | bigint | 上次执行 run id |
| created_at/updated_at/deleted | - | 通用字段 |

`crawler_job_run` 表设计：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | bigint | 主键 |
| job_id | bigint | 任务 ID |
| job_code | varchar(64) | 任务编码快照 |
| trigger_type | varchar(32) | manual/cron/api |
| start_time | datetime | 开始时间 |
| end_time | datetime | 结束时间 |
| duration_ms | int | 耗时 |
| status | varchar(32) | running/success/failed/skipped |
| retry_count | int | 已重试次数 |
| success_count | int | 写入成功数 |
| failure_count | int | 失败数 |
| message | text | 摘要信息 |
| error_message | text | 错误详情 |
| trace_id | varchar(128) | 链路 ID |
| created_at/updated_at/deleted | - | 通用字段 |

### 3.2 D-P2：数据源适配器接口

落地任务：D-002。

业务价值：

- 阶段 D 不再直接依赖具体数据源实现，新数据源可通过实现接口或配置直接接入。
- 适配器返回统一 DTO，清洗和写入由 `CrawlerRunner` 统一处理。

接口：

- `MatchDataSourceAdapter#fetchMatches(query)`
- `OddsDataSourceAdapter#fetchOdds(query)`
- `NewsDataSourceAdapter#fetchNews(query)`
- `InjuryDataSourceAdapter#fetchInjuries(query)`

工厂：

- `CrawlerDataSourceFactory` 根据 `data_source.sourceType` 选择实现：
  - `internal` / `manual`：使用 `InternalMatchDataSourceAdapter`，输出内置示例数据，便于联调。
  - `http`：使用 `HttpJsonDataSourceAdapter`，按 `paramsJson` 解析为查询字符串，调用 `data_source.apiUrl` 后用 `JsonPath`/键名映射解析。
  - `custom`：交给业务方扩展，本阶段提供 `HttpJsonDataSourceAdapter` 作为通用兜底实现。

### 3.3 D-P3：搜索服务适配器

落地任务：D-003。

业务价值：

- 把新闻检索从硬编码切换为可替换的搜索服务。
- 支持 Tavily、SerpAPI、Bing、自定义 HTTP 接口，配置驱动切换。

接口：`CrawlerSearchService#search(query, limit)`，返回 `List<SearchResultItem>`。

实现：

- `TavilySearchService` / `SerpApiSearchService` / `BingSearchService`：使用 `RestClient` 调用对应接口，并复用 `ProviderConnectionTestApplicationService` 的短超时设置。
- `HttpJsonSearchService`：通用兜底实现，按 `dataSourceId` 关联的数据源配置访问，并尝试多种常见返回结构（`results[].title/url/snippet`、`data[].title/url/snippet`）。
- `NoopSearchService`：当未配置时使用，仅返回空列表，避免任务因搜索失败直接失败。

### 3.4 D-P4：采集任务

落地任务：D-004、D-005、D-006、D-008。

业务价值：

- 阶段 D 真正落地的"业务结果"。
- 通过适配器 → 清洗 → 写入 → 运行记录的完整链路，使"自动采集"具备业务价值。

实现要点：

- 赛程采集：按联赛名/日期窗口拉取，标准化球队名、赛事名、比赛时间后 upsert 到 `football_match`。
- 赔率采集：按比赛 ID 拉取胜平负/让球/大小球，标准化 `source`、盘口名、`changeDirection` 后写入 `match_odds`。
- 新闻采集：基于 `match.leagueName/homeTeam/awayTeam` 生成检索词，使用 `CrawlerSearchService` 拉取候选结果，按关键字去重，写入 `match_news`。
- 清洗：`CrawlerDataNormalizer` 提供以下工具：
  - `normalizeTeamName(name)`：去前后空白、合并全/半角空格、去除俱乐部常见后缀（FC/CF/俱乐部），输出小写比较键。
  - `normalizeLeagueName(name)`：将 "英格兰超级联赛"/"Premier League" 等归一为内置别名映射。
  - `normalizeSource(source)`：将空值替换为 `data_source.name`，避免脏数据。
  - `parseMatchTime(value)`：兼容 `ISO8601` / `yyyy-MM-dd HH:mm` / `yyyy/MM/dd HH:mm`。
  - `classifySentiment(title)`：根据关键词（"伤停""缺阵""红牌"/"连胜""晋级""复出"）粗分类正负。

### 3.5 D-P5：失败重试与运行记录

落地任务：D-009。

实现要点：

- `CrawlerRunner` 统一包装 `try/catch`，记录开始时间、结束时间、写入条数、失败条数、错误信息。
- 内部对适配器调用做 `attempt=0..maxRetry` 指数退避重试（1s/3s/9s 上限），重试用尽才记为失败。
- 任务运行结果通过 `@OperationAudit` 不重复写，单独写 `crawler_job_run`。

### 3.6 D-P6：定时任务调度

落地任务：D-010。

实现要点：

- `CrawlerScheduler`：使用 Spring Task 的 `TaskScheduler`，每分钟扫描一次启用任务。
- 任务的 `cron_expression` 字段兼容 5 段或 6 段，使用 `CronExpression.parse(...)` 解析，并计算 next fire time。
- 当 `now >= next fire time` 时调用 `CrawlerRunner.run(jobId, "cron")`。
- 提供 `runNow(jobId)` 接口供管理后台手动执行。

### 3.7 D-P7：采集任务后台页面

落地任务：D-011。

页面：

- 路由：`/admin/crawler-jobs`
- 列表：任务编码、类型、cron、状态、上次执行、上次结果、操作。
- 操作：启停切换、手动执行（确认后调用 `/admin/crawler/jobs/{id}/run`）、查看运行日志（抽屉展示最近 20 条 `crawler_job_run`）。
- 表单：新增/编辑采集任务，支持选择数据源、搜索服务商、cron、参数 JSON、是否启用。

## 4. 后续阶段建议

- D-007：伤停自动采集。公开数据源（Transfermarkt/ESPN）多需 Playwright，阶段 D 暂以内置样本作为兜底，后续 D-013 引入 Playwright 后再真实接入。
- D-012：代理 IP 池。可在 `data_source` 增加 `proxy_enabled` 字段，扩展 `HttpJsonDataSourceAdapter` 读取代理；阶段 D 已经为该字段预留。
- D-013：Playwright/Selenium。需要新增浏览器实例的生命周期管理，建议作为单独子阶段。

## 5. 阶段 D 总体验收清单

- `crawler_job`、`crawler_job_run` 表迁移成功。
- 适配器接口存在且至少有内置示例实现。
- 至少 3 个内置任务可在管理后台被启用、运行、查看运行日志。
- 失败任务在 `crawler_job_run` 中能看到重试次数和错误信息。
- 管理后台采集任务页面可访问、可启停、可手动执行。
- `mvn -q -f backend/pom.xml -DskipTests package` 通过。
- `cd frontend && npm run build` 通过。
