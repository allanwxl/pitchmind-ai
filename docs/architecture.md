# 项目总体架构

## 1. 架构目标

平台第一阶段采用前后端分离的单体多模块架构。后端使用 Spring Boot 3 多模块 Maven 工程组织业务边界，前端使用 Vue 3 + TypeScript + Vite 构建管理后台和用户端页面，基础设施使用 MySQL、Redis、MinIO 和 Nginx。

架构设计优先满足以下目标：

- MVP 快速落地，先支持人工录入和手动 AI 分析
- AI 服务商、搜索服务商、数据源可配置、可扩展
- 智能体分析流程可编排、可审计、可回放
- 敏感密钥加密存储，前端只展示脱敏信息
- 输出内容遵循合规约束，不承诺结果、不诱导投注

## 2. 系统分层

```mermaid
flowchart TD
    U["普通用户 / 管理员"] --> FE["Vue 3 前端"]
    FE --> Nginx["Nginx / API 反向代理"]
    Nginx --> Boot["Spring Boot 应用"]

    Boot --> Admin["管理端接口模块"]
    Boot --> Api["用户端接口模块"]
    Boot --> Auth["认证与权限模块"]
    Boot --> Match["比赛模块"]
    Boot --> Odds["赔率盘口模块"]
    Boot --> AI["AI 智能体模块"]
    Boot --> Report["分析报告模块"]
    Boot --> Crawler["数据采集模块"]
    Boot --> System["系统配置模块"]

    Match --> MySQL[(MySQL)]
    Odds --> MySQL
    AI --> MySQL
    Report --> MySQL
    Auth --> Redis[(Redis)]
    Report --> MinIO[(MinIO)]

    AI --> Providers["AI 服务商"]
    Crawler --> Search["搜索服务商"]
    Crawler --> DataSources["赛事 / 赔率 / 新闻数据源"]
```

## 3. 后端架构形态

后端采用 Maven 多模块单体，运行时先由一个 `platform-boot` 应用统一启动。这样可以在 MVP 阶段降低部署复杂度，同时通过模块边界保留后续拆分成独立服务的可能性。

关键约定：

- 包结构按业务域组织，而不是简单按 controller/service/mapper 横向铺开
- API 层只暴露 DTO，不直接暴露数据库实体
- 服务层负责业务规则、事务、审计、合规过滤
- 外部 AI、搜索、数据源调用统一走适配器接口
- 模块间通过应用服务和领域 DTO 交互，避免直接跨模块访问 Mapper

## 4. 核心数据流

### 4.1 MVP 人工录入数据流

```mermaid
sequenceDiagram
    participant Admin as 管理员
    participant AdminApi as 管理端接口
    participant Match as 比赛模块
    participant Odds as 赔率模块
    participant DB as MySQL

    Admin->>AdminApi: 录入比赛信息
    AdminApi->>Match: 保存比赛
    Match->>DB: 写入 football_match
    Admin->>AdminApi: 录入赔率信息
    AdminApi->>Odds: 保存赔率快照
    Odds->>DB: 写入 match_odds
```

### 4.2 AI 分析流程

```mermaid
sequenceDiagram
    participant Admin as 管理员
    participant Report as 报告模块
    participant AI as AI 智能体模块
    participant Provider as AI 服务商
    participant DB as MySQL

    Admin->>Report: 手动触发生成报告
    Report->>DB: 读取比赛、赔率、新闻、伤停
    Report->>AI: 执行智能体编排
    AI->>Provider: 按顺序调用多个智能体
    Provider-->>AI: 返回结构化分析结果
    AI-->>Report: 汇总概率、风险和结论
    Report->>DB: 保存草稿报告和调用日志
    Admin->>Report: 审核发布
```

## 5. AI 调用层设计

AI 模块抽象三个核心概念：

- `AiProvider`: OpenAI、Claude、DeepSeek、MiniMax、Mimo、自定义 OpenAI Compatible API
- `AiAgent`: 基础面、赔率、新闻、战术、风险、综合预测等智能体
- `AiWorkflow`: 按执行顺序编排多个智能体，并把上游结果作为下游上下文

AI 调用层需要内置：

- 模型路由与优先级
- 超时和失败重试
- Token 消耗统计
- 请求与响应日志
- JSON 输出解析与校验
- 合规词和风险提示过滤

## 6. 数据采集层设计

MVP 暂不实现复杂自动爬虫，但保留采集抽象：

- `MatchDataSource`: 赛程和比赛基础数据
- `OddsDataSource`: 胜平负、让球、大小球赔率
- `NewsDataSource`: 球队新闻、伤停、发布会、天气、场地
- `SearchProvider`: Tavily、SerpAPI、Bing、MiniMax、Mimo、自定义搜索

第二阶段可将 Spring Task 升级为 XXL-JOB，采集任务单独部署。

## 7. 安全与合规

- 管理端使用 JWT 登录，密码使用 BCrypt
- 使用 RBAC 管理管理员权限
- API Key 加密存储，接口返回时脱敏
- 关键操作写入操作日志
- AI 输出保存前执行合规检查
- 前台固定展示风险提示：分析仅供参考，不构成投注建议

## 8. 部署架构

MVP 推荐 Docker Compose 单机部署：

```text
Nginx
  -> frontend static files
  -> backend Spring Boot API
       -> MySQL 8
       -> Redis
       -> MinIO
       -> AI / Search / Data providers
```

后续当采集任务、AI 生成任务变重后，再拆分为独立 worker 或任务服务。

