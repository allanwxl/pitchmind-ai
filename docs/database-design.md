# 数据库设计

## 1. 设计原则

- MVP 优先覆盖配置、赛事、赔率、AI 报告和审计日志
- 表名使用小写下划线
- 主键统一使用 `bigint`
- 所有核心业务表保留 `created_at`、`updated_at`、`deleted`
- 可审计配置表保留 `created_by`、`updated_by`
- 敏感字段只保存加密值或哈希值

## 2. 核心表

### admin_user

管理员账号表。

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | bigint | 主键 |
| username | varchar(64) | 登录名 |
| password_hash | varchar(255) | BCrypt 密码哈希 |
| nickname | varchar(64) | 昵称 |
| status | tinyint | 状态 |
| last_login_at | datetime | 最后登录时间 |

### ai_provider

AI 服务商配置表。

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | bigint | 主键 |
| name | varchar(64) | 服务商名称 |
| api_base_url | varchar(255) | API 地址 |
| api_key_encrypted | text | 加密后的 API Key |
| model_name | varchar(128) | 模型名称 |
| temperature | decimal(4,2) | 温度参数 |
| max_tokens | int | 最大 Token |
| timeout_seconds | int | 超时时间 |
| priority | int | 优先级 |
| status | tinyint | 是否启用 |

### search_provider

联网搜索服务商配置表。

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | bigint | 主键 |
| name | varchar(64) | 服务商名称 |
| api_url | varchar(255) | API 地址 |
| api_key_encrypted | text | 加密后的 API Key |
| provider_type | varchar(32) | news/web/sports/custom |
| daily_limit | int | 每日限额 |
| priority | int | 优先级 |
| status | tinyint | 是否启用 |

### ai_agent

智能体配置表。

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | bigint | 主键 |
| name | varchar(64) | 智能体名称 |
| provider_id | bigint | AI 服务商 ID |
| system_prompt | text | 系统提示词 |
| user_prompt_template | text | 用户提示词模板 |
| output_format | varchar(32) | json/markdown |
| sort_order | int | 执行顺序 |
| status | tinyint | 是否启用 |

### football_match

比赛基础信息表。

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | bigint | 主键 |
| external_id | varchar(128) | 外部数据源 ID |
| league_name | varchar(128) | 赛事名称 |
| season | varchar(32) | 赛季 |
| match_time | datetime | 比赛时间 |
| home_team | varchar(128) | 主队 |
| away_team | varchar(128) | 客队 |
| status | varchar(32) | scheduled/live/finished/cancelled |
| home_score | int | 主队比分 |
| away_score | int | 客队比分 |

### match_odds

赔率快照表。

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | bigint | 主键 |
| match_id | bigint | 比赛 ID |
| odds_type | varchar(32) | win_draw_win/handicap/over_under |
| home_win | decimal(8,3) | 主胜赔率 |
| draw | decimal(8,3) | 平局赔率 |
| away_win | decimal(8,3) | 客胜赔率 |
| handicap | decimal(5,2) | 让球数 |
| over_under_line | decimal(5,2) | 大小球盘口 |
| source | varchar(64) | 数据来源 |
| collect_time | datetime | 采集时间 |

### match_news

比赛相关新闻表。

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | bigint | 主键 |
| match_id | bigint | 比赛 ID |
| title | varchar(255) | 标题 |
| url | varchar(512) | 来源链接 |
| source | varchar(64) | 来源 |
| summary | text | 摘要 |
| published_at | datetime | 发布时间 |

### ai_analysis_report

AI 分析报告表。

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | bigint | 主键 |
| match_id | bigint | 比赛 ID |
| report_content | longtext | 报告正文 |
| home_win_probability | decimal(5,2) | 主胜概率 |
| draw_probability | decimal(5,2) | 平局概率 |
| away_win_probability | decimal(5,2) | 客胜概率 |
| predicted_score | varchar(32) | 比分预测 |
| confidence_score | int | 信心指数 |
| risk_level | varchar(32) | 风险等级 |
| compliance_status | varchar(32) | 合规状态 |
| status | varchar(32) | draft/published/rejected |
| generated_at | datetime | 生成时间 |
| published_at | datetime | 发布时间 |

### ai_call_log

AI 调用日志表。

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | bigint | 主键 |
| provider_id | bigint | AI 服务商 ID |
| agent_id | bigint | 智能体 ID |
| match_id | bigint | 比赛 ID |
| request_id | varchar(128) | 请求 ID |
| prompt_tokens | int | 输入 Token |
| completion_tokens | int | 输出 Token |
| latency_ms | int | 耗时 |
| success | tinyint | 是否成功 |
| error_message | text | 错误信息 |

## 3. 索引建议

- `football_match(match_time, league_name, status)`
- `match_odds(match_id, odds_type, collect_time)`
- `match_news(match_id, published_at)`
- `ai_analysis_report(match_id, status)`
- `ai_call_log(match_id, agent_id, created_at)`

