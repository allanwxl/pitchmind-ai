# SQL 索引清单（阶段 J-006）

本清单列出当前系统的核心查询路径与已落地索引，作为慢查询排查参考。

## 1. 核心表与索引

### 1.1 `football_match`
| 索引 | 列 | 适用查询 |
| --- | --- | --- |
| `idx_match_time_league_status` | match_time, league_name, status | `/api/matches` 列表按日期/赛事/状态筛选 |
| `idx_match_teams_time` | home_team_id, away_team_id, match_time | 球队资料 + 近期战绩 |
| `idx_match_result_recorded`（V12 新增） | match_result, result_recorded_at | 命中率统计按赛果聚合 |

### 1.2 `match_odds`
| 索引 | 列 | 适用查询 |
| --- | --- | --- |
| `idx_odds_match_type_time` | match_id, odds_type, collect_time | 比赛详情历史赔率曲线 |
| `idx_odds_match_type_source_time`（V7 新增） | match_id, odds_type, source, collect_time | 多来源赔率曲线 |

### 1.3 `ai_analysis_report`
| 索引 | 列 | 适用查询 |
| --- | --- | --- |
| `idx_report_match_status` | match_id, status | 用户端最新已发布 |
| `idx_report_match_published`（V9 新增） | match_id, published_at | 用户端报告历史 |
| `idx_report_status_match`（V9 新增） | status, match_id | 后台报告分页 |

### 1.4 `ai_call_log`
| 索引 | 列 | 适用查询 |
| --- | --- | --- |
| `idx_ai_call_match_agent_created` | match_id, agent_id, created_at | 按比赛/智能体回溯调用 |
| `idx_ai_call_provider_created`（V10 新增） | provider_id, created_at | 服务商成本/失败率聚合 |
| `idx_ai_call_agent_created`（V10 新增） | agent_id, created_at | 智能体维度统计 |

### 1.5 `prediction_result`
| 索引 | 列 | 适用查询 |
| --- | --- | --- |
| `uk_prediction_result_report` | report_id | 报告去重 |
| `idx_prediction_result_match` | match_id | 命中重算 |
| `idx_prediction_result_agent` | agent_id | 智能体维度 |
| `idx_prediction_result_status` | status, evaluated_at | 待评估/已评估 |

### 1.6 `crawler_job` / `crawler_job_run`
| 索引 | 列 | 适用查询 |
| --- | --- | --- |
| `uk_crawler_job_code` | job_code | 任务去重 |
| `idx_crawler_job_type_enabled` | job_type, enabled, priority | 调度扫描 |
| `idx_crawler_job_run_job` | job_id, start_time | 任务运行历史 |
| `idx_crawler_job_run_status` | status, start_time | 失败聚合 |

### 1.7 `operation_log`
| 索引 | 列 | 适用查询 |
| --- | --- | --- |
| `idx_operation_log_created` | created_at | 后台日志分页 |
| `idx_operation_log_operator_created` | operator_id, created_at | 按操作人聚合 |
| `idx_operation_log_module_action_created` | module, action, created_at | 按模块动作筛选 |
| `idx_operation_log_target` | target_type, target_id | 目标反查 |

## 2. 已知可能慢查询

- `MatchContextBuilder.build` 中 `upcomingMatches` 走 `idx_match_time_league_status` 的前缀列；记录上限 50
- `AccuracyStatisticsService.overview/breakdown/bias` 全表扫描后可考虑按时间分区；MVP 阶段样本量小，未做表分区
- `CrawlerScheduler.dispatch` 每分钟扫描 `crawler_job`（启用任务），已用 `idx_crawler_job_type_enabled`

## 3. 待办（不在 J-006 范围）

- 数据库分库分表 / 按月分区（数据增长后）
- 慢查询日志接入（G阶段之后）
- MySQL `EXPLAIN` 巡检脚本（每季度人工执行）