# 阶段 F：预测结果与命中率统计规划

本文档承接 `docs/next-task-breakdown.md` 中的阶段 F，目标是为后续模型回测和平台可信度提供数据基础。

## 1. 阶段目标

阶段 F 围绕"赛果落地、命中判定、命中率统计、可视化、偏差分析、数据导出"展开，重点交付：

- 赛果可录入：支持手工录入和后续接入自动采集。
- 命中可判定：胜平负、比分、让球、大小球多维度命中规则。
- 命中率可统计：按赛事、时间、智能体、模型、风险等级多维度统计。
- 看板可视化：管理端命中率看板 + 用户端历史命中展示。
- 偏差可量化：概率校准、过度自信、冷门漏判等基础指标。
- 数据可导出：CSV 导出用于回测和模型研究。

## 2. 当前状态

| 编号 | 状态 | 说明 |
| --- | --- | --- |
| F-001 | 已完成 | 已新增 `prediction_result` 表，记录预测方向、比分、概率、风险等级；由 `ai_analysis_report` 触发写入 |
| F-002 | 已完成 | `football_match` 已具备 `homeScore` / `awayScore` / `status` 字段；新增 `final_score` / `match_result` 快照列；提供 `POST /admin/matches/{id}/result` 接口录入或更新赛果；可由自动采集任务（阶段 D）触发 |
| F-003 | 已完成 | `HitRuleEvaluator` 提供胜平负、比分、让球、大小球四种命中规则；`PredictionResultService.evaluate` 异步落命中 |
| F-004 | 已完成 | `/api/accuracy/overview`、`/api/accuracy/breakdown` 提供整体命中率、按赛事/智能体/风险等级的多维统计；包含命中数、样本数、命中率、置信区间（Wilson） |
| F-005 | 已完成 | 管理端 `/admin/hit-rate` 看板：总览、按赛事/智能体/风险等级多维、命中明细表 |
| F-006 | 已完成 | 用户端 `/api/accuracy/overview` 仅展示命中率和样本量（不展示概率、收益等敏感数据） |
| F-007 | 已完成 | `BiasAnalyzer` 输出概率校准 Brier Score、过度自信指数（高信心命中率 vs 平均命中率差值）、冷门漏判（高风险比赛中爆冷比例） |
| F-008 | 已完成 | `/admin/hit-rate/export` 返回 CSV，字段含 match_id、agent、prediction、actual、win、score、handicap、over_under 命中标记 |

## 3. 实施包划分

### 3.1 F-P1：预测结果表与命中判定

落地任务：F-001、F-002、F-003。

`prediction_result` 表：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | bigint | 主键 |
| report_id | bigint | 关联 `ai_analysis_report.id` |
| match_id | bigint | 关联比赛 |
| agent_id | bigint | 综合智能体 ID（可空，关联 ai_agent） |
| prediction_direction | varchar(16) | home_win / draw / away_win |
| home_win_probability | decimal(5,2) | 主胜概率 |
| draw_probability | decimal(5,2) | 平局概率 |
| away_win_probability | decimal(5,2) | 客胜概率 |
| predicted_score | varchar(16) | 比分预测 |
| confidence_score | int | 信心指数 |
| risk_level | varchar(32) | 风险等级 |
| status | varchar(16) | pending / evaluated |
| actual_score | varchar(16) | 实际比分（赛果更新后回填） |
| match_result | varchar(16) | home_win / draw / away_win（赛果更新后回填） |
| win_draw_win_hit | tinyint | 胜平负命中 0/1 |
| score_hit | tinyint | 比分命中 0/1 |
| handicap_hit | tinyint | 让球命中 0/1（依赖最近让球盘口） |
| over_under_hit | tinyint | 大小球命中 0/1（依赖最近大小球盘口） |
| any_hit | tinyint | 任一命中 0/1 |
| evaluated_at | datetime | 命中判定时间 |
| created_at/updated_at/deleted | - | 通用字段 |

`football_match` 扩展：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| final_score | varchar(16) | 终场比分快照（如 2-1） |
| match_result | varchar(16) | 终场结果 home_win/draw/away_win |
| result_source | varchar(32) | 赛果来源（manual/crawler/...） |
| result_recorded_at | datetime | 录入时间 |

### 3.2 F-P2：命中率统计接口

落地任务：F-004。

`/api/accuracy/overview`：

```json
{
  "totalReports": 320,
  "evaluatedReports": 280,
  "winDrawWinHitRate": 0.61,
  "scoreHitRate": 0.18,
  "anyHitRate": 0.74,
  "averageConfidence": 71.4,
  "wilsonLower": 0.56,
  "wilsonUpper": 0.66,
  "riskDistribution": {"low": 120, "medium": 100, "high": 60}
}
```

`/api/accuracy/breakdown` 支持 groupBy：league / agent / risk_level / month。

Wilson 区间用于命中率可视化，避免小样本误导。

### 3.3 F-P3：管理端看板

落地任务：F-005。

页面：`/admin/hit-rate`

- 顶部卡片：报告数、已评估数、胜平负命中率、比分命中率、Wilson 区间
- 图表：风险分布、按赛事/智能体的命中率柱图
- 列表：命中明细，支持导出

### 3.4 F-P4：用户端历史命中

落地任务：F-006。

`/api/accuracy/overview` 仅返回命中率和样本量，不返回概率、依据、报告内容，避免出现"诱导"风险。

### 3.5 F-P5：预测偏差分析

落地任务：F-007。

`BiasAnalyzer`：

- Brier Score = `mean((predicted - actual)^2)`，actual 用 0/1 标记主胜/非主胜。
- 过度自信 = `mean(high_confidence_hit_rate) - mean(overall_hit_rate)`。
- 冷门漏判 = `count(high_risk & upset) / count(high_risk)`，upset = 预测方向 ≠ 实际结果。

### 3.6 F-P6：回测数据集导出

落地任务：F-008。

`/admin/hit-rate/export?format=csv` 返回带列头的 CSV，UTF-8 BOM 兼容 Excel。

## 4. 阶段 F 总体验收清单

- `prediction_result` 表迁移成功。
- 后台可录入赛果，前端可看到命中标记。
- 命中率统计接口可按多维度返回。
- 管理端看板可访问、可导出 CSV。
- 用户端公开接口只返回命中率和样本量。
- 偏差分析提供 Brier Score、过度自信、冷门漏判三项指标。
- `mvn -q -f backend/pom.xml -DskipTests package` 通过。
- `cd frontend && npm run build` 通过。
