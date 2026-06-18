# MVP 任务拆解

## 1. MVP 目标

第一版目标是做出可运营的最小闭环：

管理员可以登录后台，配置 AI 服务商、搜索服务商和智能体，录入比赛与赔率，手动触发 AI 分析，审核发布报告；普通用户可以查看比赛列表、比赛详情、赔率历史和已发布 AI 分析报告。

暂不做自动爬虫复杂调度、会员付费、实时比分推送、App、小程序和自建预测模型。

## 2. 里程碑

| 里程碑 | 目标 | 建议优先级 |
| --- | --- | --- |
| M1 后端基础 | 项目能启动，数据库可迁移，统一响应和认证完成 | P0 |
| M2 管理配置 | 管理员可维护 AI 服务商、搜索服务商、智能体 | P0 |
| M3 赛事数据 | 管理员可录入比赛、赔率、新闻，用户可查询 | P0 |
| M4 AI 报告 | 可手动触发多智能体分析，保存草稿并发布 | P0 |
| M5 前端闭环 | 管理后台和用户端核心页面可用 | P0 |
| M6 部署验收 | 本地 Docker Compose 和基础部署文档可用 | P1 |

## 3. 后端基础任务

| 编号 | 任务 | 交付物 | 优先级 |
| --- | --- | --- | --- |
| BE-001 | 完善 `platform-common` 统一响应结构 | `ApiResponse`、分页响应、错误码 | P0 |
| BE-002 | 完善全局异常处理 | `@ControllerAdvice`、参数校验异常处理 | P0 |
| BE-003 | 配置 MyBatis Plus | Mapper 扫描、逻辑删除、时间字段填充 | P0 |
| BE-004 | 完善 Flyway 初始化脚本 | 核心表、索引、基础管理员账号 | P0 |
| BE-005 | 增加基础审计字段模型 | 创建时间、更新时间、删除标记 | P1 |
| BE-006 | 增加 TraceId 日志链路 | 请求过滤器、日志字段 | P1 |

## 4. 认证与权限任务

| 编号 | 任务 | 交付物 | 优先级 |
| --- | --- | --- | --- |
| AUTH-001 | 实现管理员登录接口 | `POST /admin/auth/login` | P0 |
| AUTH-002 | 实现 JWT 生成与校验 | Token 工具、认证过滤器 | P0 |
| AUTH-003 | 实现当前用户接口 | `GET /admin/auth/profile` | P0 |
| AUTH-004 | 接入 Spring Security | `/admin/**` 鉴权、`/api/**` 放行 | P0 |
| AUTH-005 | 实现 BCrypt 密码校验 | 初始化管理员密码哈希 | P0 |
| AUTH-006 | RBAC 表和权限注解预留 | 角色、权限、菜单扩展点 | P1 |

## 5. 系统配置任务

| 编号 | 任务 | 交付物 | 优先级 |
| --- | --- | --- | --- |
| SYS-001 | AI 服务商 CRUD | 列表、新增、修改、启停 | P0 |
| SYS-002 | AI Key 加密和脱敏 | 加密存储、脱敏返回 | P0 |
| SYS-003 | 搜索服务商 CRUD | 列表、新增、修改、启停 | P0 |
| SYS-004 | 智能体 CRUD | 绑定服务商、提示词、输出格式、排序 | P0 |
| SYS-005 | 服务商可用性测试接口 | 测试 AI 或搜索接口连通性 | P1 |
| SYS-006 | 操作日志记录 | 配置变更和报告发布日志 | P1 |

## 6. 赛事与赔率任务

| 编号 | 任务 | 交付物 | 优先级 |
| --- | --- | --- | --- |
| MATCH-001 | 比赛管理 CRUD | 管理端比赛列表、新增、修改、删除 | P0 |
| MATCH-002 | 用户端比赛列表 | 日期、赛事、风险等级筛选 | P0 |
| MATCH-003 | 比赛详情查询 | 基础信息、双方球队、最新报告概览 | P0 |
| MATCH-004 | 赔率快照录入 | 胜平负、让球、大小球 | P0 |
| MATCH-005 | 赔率历史查询 | `GET /api/matches/{id}/odds/history` | P0 |
| MATCH-006 | 比赛新闻录入 | 管理端维护标题、摘要、来源链接 | P1 |
| MATCH-007 | 用户端新闻查询 | `GET /api/matches/{id}/news` | P1 |

## 7. AI 报告任务

| 编号 | 任务 | 交付物 | 优先级 |
| --- | --- | --- | --- |
| AI-001 | 定义 AI Provider 适配器接口 | OpenAI Compatible 调用抽象 | P0 |
| AI-002 | 实现 OpenAI Compatible 适配器 | 支持 base_url、api_key、model | P0 |
| AI-003 | 智能体执行器 | 按 `sort_order` 执行启用智能体 | P0 |
| AI-004 | Prompt 上下文组装 | 比赛、赔率、新闻、历史数据输入 | P0 |
| AI-005 | AI 调用日志 | 请求耗时、Token、成功失败、错误信息 | P0 |
| AI-006 | 报告生成接口 | `POST /admin/reports/generate` | P0 |
| AI-007 | 报告草稿保存 | `ai_analysis_report` 写入 draft | P0 |
| AI-008 | 报告发布与驳回 | 发布后用户端可见 | P0 |
| AI-009 | 合规词过滤 | 避免必中、稳赚、重仓等表述 | P0 |
| AI-010 | AI 失败兜底 | 超时、重试、错误提示和日志 | P1 |

## 8. 管理后台前端任务

| 编号 | 任务 | 交付物 | 优先级 |
| --- | --- | --- | --- |
| ADM-FE-001 | 初始化 Vue 3 工程 | Vite、TypeScript、Element Plus、Pinia | P0 |
| ADM-FE-002 | 登录页 | 管理员登录、Token 存储 | P0 |
| ADM-FE-003 | 后台布局 | 侧边栏、顶部栏、路由守卫 | P0 |
| ADM-FE-004 | AI 服务商页面 | 列表、表单、启停、密钥脱敏 | P0 |
| ADM-FE-005 | 搜索服务商页面 | 列表、表单、启停 | P0 |
| ADM-FE-006 | 智能体页面 | 提示词编辑、执行顺序、绑定模型 | P0 |
| ADM-FE-007 | 比赛管理页面 | 列表、筛选、新增、编辑 | P0 |
| ADM-FE-008 | 赔率录入页面 | 赔率快照表单、历史列表 | P0 |
| ADM-FE-009 | 报告管理页面 | 生成、预览、发布、驳回 | P0 |

## 9. 用户端前端任务

| 编号 | 任务 | 交付物 | 优先级 |
| --- | --- | --- | --- |
| WEB-FE-001 | 用户端首页/比赛列表 | 日期、赛事、热门、高风险筛选 | P0 |
| WEB-FE-002 | 比赛详情页 | 基础信息、赔率、新闻、报告入口 | P0 |
| WEB-FE-003 | AI 报告展示 | 概率、信心指数、风险等级、正文 | P0 |
| WEB-FE-004 | 赔率曲线 | ECharts 展示赔率变化 | P1 |
| WEB-FE-005 | 合规风险提示 | 页面固定展示理性参考声明 | P0 |
| WEB-FE-006 | 响应式适配 | 手机和桌面基础可用 | P1 |

## 10. 部署与验收任务

| 编号 | 任务 | 交付物 | 优先级 |
| --- | --- | --- | --- |
| OPS-001 | 完善 Docker Compose | MySQL、Redis、MinIO、后端、前端 | P1 |
| OPS-002 | 增加环境变量模板 | `.env.example` | P1 |
| OPS-003 | 编写本地启动文档 | 数据库启动、后端启动、前端启动 | P1 |
| OPS-004 | 初始化管理员账号 | 可登录后台 | P0 |
| OPS-005 | 基础冒烟测试 | 登录、配置、录入、生成、发布、查看 | P0 |

## 11. MVP 验收标准

- 管理员可以成功登录后台
- 管理员可以新增并启用 AI 服务商
- 管理员可以新增智能体并配置提示词
- 管理员可以录入一场比赛和至少一组赔率
- 管理员可以手动生成 AI 分析报告
- 报告生成失败时有明确错误日志
- 管理员可以发布报告
- 普通用户可以查看已发布报告
- 前台页面展示“不构成投注建议”的风险提示
- 后端构建通过，数据库迁移可执行

## 12. 推荐开发顺序

1. BE-001 到 BE-006：后端基础能力
2. AUTH-001 到 AUTH-005：后台登录闭环
3. SYS-001 到 SYS-004：配置能力
4. MATCH-001 到 MATCH-005：比赛和赔率闭环
5. AI-001 到 AI-009：报告生成闭环
6. ADM-FE-001 到 ADM-FE-009：管理后台闭环
7. WEB-FE-001 到 WEB-FE-005：用户端展示闭环
8. OPS-001 到 OPS-005：部署和验收

## 13. 当前执行状态

| 范围 | 状态 | 说明 |
| --- | --- | --- |
| BE-001 到 BE-006 | 已完成 | 统一响应、分页响应、错误码、全局异常、MyBatis Plus、审计字段、TraceId |
| AUTH-001 到 AUTH-005 | 已完成 | 管理员登录、JWT、当前用户接口、Spring Security、BCrypt |
| SYS-001 到 SYS-004 | 已完成 | AI 服务商、搜索服务商、智能体 CRUD，API Key 加密存储和脱敏返回 |
| MATCH-001 到 MATCH-005 | 已完成 | 比赛管理、用户端比赛列表/详情、赔率录入、赔率历史查询 |
| AI-001 到 AI-009 | 已完成 | OpenAI Compatible 适配器、智能体执行、AI 调用日志、报告生成/发布/驳回、合规过滤 |
| ADM-FE-001 到 ADM-FE-009 | 已完成 | Vue 3 后台工程、登录、后台布局、服务商、智能体、比赛赔率、报告管理 |
| WEB-FE-001 到 WEB-FE-005 | 已完成 | 用户端比赛列表、详情、赔率曲线、已发布报告展示、合规风险提示 |
| WEB-FE-006 | 部分完成 | 已做基础响应式适配，仍建议后续用真实设备补视觉验收 |

本地已通过 `mvn -q -f backend/pom.xml -DskipTests package` 构建验证。当前机器未安装 Docker，暂未执行 MySQL/Flyway/登录接口的运行时冒烟测试。

前端已通过 `npm run build` 构建验证，并启动开发服务器 `http://localhost:5173/`。当前工具发现未暴露 in-app Browser 控制能力，暂未做浏览器截图验收。

### 已落地接口

| 接口 | 方法 | 说明 |
| --- | --- | --- |
| `/admin/auth/login` | POST | 管理员登录 |
| `/admin/auth/profile` | GET | 当前管理员信息 |
| `/admin/ai/providers` | GET/POST | AI 服务商列表和新增 |
| `/admin/ai/providers/{id}` | PUT | 修改 AI 服务商 |
| `/admin/ai/providers/{id}/status` | PATCH | 启停 AI 服务商 |
| `/admin/search/providers` | GET/POST | 搜索服务商列表和新增 |
| `/admin/search/providers/{id}` | PUT | 修改搜索服务商 |
| `/admin/search/providers/{id}/status` | PATCH | 启停搜索服务商 |
| `/admin/agents` | GET/POST | 智能体列表和新增 |
| `/admin/agents/{id}` | PUT | 修改智能体 |
| `/admin/agents/{id}/status` | PATCH | 启停智能体 |
| `/admin/matches` | GET/POST | 管理端比赛列表和新增 |
| `/admin/matches/{id}` | GET/PUT/DELETE | 比赛详情、修改和删除 |
| `/admin/matches/{matchId}/odds` | GET/POST | 赔率历史和赔率快照录入 |
| `/admin/reports` | GET | 管理端报告列表 |
| `/admin/reports/{id}` | GET | 管理端报告详情 |
| `/admin/reports/generate` | POST | 手动生成 AI 分析报告 |
| `/admin/reports/{id}/publish` | POST | 发布报告 |
| `/admin/reports/{id}/reject` | POST | 驳回报告 |
| `/api/matches` | GET | 用户端比赛列表 |
| `/api/matches/{id}` | GET | 用户端比赛详情 |
| `/api/matches/{matchId}/odds/history` | GET | 用户端赔率历史 |
| `/api/matches/{matchId}/report` | GET | 用户端查看比赛已发布报告 |
| `/api/reports/latest` | GET | 用户端最新已发布报告 |
