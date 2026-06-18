# API 设计

## 1. 通用响应

```json
{
  "code": 0,
  "message": "ok",
  "data": {},
  "traceId": "request-trace-id"
}
```

分页响应：

```json
{
  "items": [],
  "page": 1,
  "pageSize": 20,
  "total": 0
}
```

## 2. 管理端接口

| 接口 | 方法 | 说明 |
| --- | --- | --- |
| `/admin/auth/login` | POST | 管理员登录 |
| `/admin/auth/profile` | GET | 当前管理员信息 |
| `/admin/ai/providers` | GET | AI 服务商列表 |
| `/admin/ai/providers` | POST | 新增 AI 服务商 |
| `/admin/ai/providers/{id}` | PUT | 修改 AI 服务商 |
| `/admin/ai/providers/{id}/status` | PATCH | 启停 AI 服务商 |
| `/admin/search/providers` | GET | 搜索服务商列表 |
| `/admin/search/providers` | POST | 新增搜索服务商 |
| `/admin/agents` | GET | 智能体列表 |
| `/admin/agents` | POST | 新增智能体 |
| `/admin/agents/{id}` | PUT | 修改智能体 |
| `/admin/matches` | GET | 管理端比赛列表 |
| `/admin/matches` | POST | 新增比赛 |
| `/admin/matches/{id}` | PUT | 修改比赛 |
| `/admin/matches/{id}/odds` | POST | 新增赔率快照 |
| `/admin/reports/generate` | POST | 手动生成 AI 报告 |
| `/admin/reports/{id}/publish` | POST | 发布报告 |
| `/admin/reports/{id}/reject` | POST | 驳回报告 |
| `/admin/logs/ai-calls` | GET | AI 调用日志 |
| `/admin/logs/operations` | GET | 操作日志 |

## 3. 用户端接口

| 接口 | 方法 | 说明 |
| --- | --- | --- |
| `/api/matches` | GET | 比赛列表 |
| `/api/matches/{id}` | GET | 比赛详情 |
| `/api/matches/{id}/odds/history` | GET | 赔率历史 |
| `/api/matches/{id}/news` | GET | 比赛新闻 |
| `/api/matches/{id}/report` | GET | 已发布分析报告 |
| `/api/reports/latest` | GET | 最新发布报告 |

## 4. 关键接口示例

### 4.1 生成 AI 报告

`POST /admin/reports/generate`

```json
{
  "matchId": 10001,
  "agentIds": [1, 2, 3, 4, 5, 6],
  "publishMode": "manual_review"
}
```

响应：

```json
{
  "reportId": 50001,
  "status": "draft"
}
```

### 4.2 用户端比赛列表筛选

`GET /api/matches?date=2026-06-16&leagueName=英超&riskLevel=medium&page=1&pageSize=20`

列表项建议字段：

```json
{
  "id": 10001,
  "leagueName": "英超",
  "matchTime": "2026-06-16T20:00:00+08:00",
  "homeTeam": "Team A",
  "awayTeam": "Team B",
  "latestOdds": {
    "homeWin": 1.85,
    "draw": 3.40,
    "awayWin": 4.20
  },
  "confidenceScore": 76,
  "riskLevel": "medium"
}
```

## 5. 接口安全

- `/admin/**` 需要 JWT
- `/api/**` MVP 可匿名访问，只展示已发布报告
- 密钥字段只允许写入和更新，不允许明文读取
- AI 报告发布接口必须记录操作日志

