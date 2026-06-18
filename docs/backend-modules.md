# 后端模块设计

## 1. Maven 模块

```text
backend/
├── pom.xml
├── platform-boot
├── platform-common
├── platform-auth
├── platform-system
├── platform-match
├── platform-odds
├── platform-ai
├── platform-report
├── platform-crawler
├── platform-admin
└── platform-api
```

## 2. 模块职责

| 模块 | 职责 |
| --- | --- |
| platform-boot | 应用启动、全局配置装配、运行时入口 |
| platform-common | 通用响应、异常、分页、审计字段、加密工具、枚举 |
| platform-auth | 管理员登录、JWT、RBAC、密码加密、权限校验 |
| platform-system | AI 服务商、搜索服务商、数据源、系统参数、操作日志 |
| platform-match | 赛事、球队、球员、伤停、新闻、历史战绩 |
| platform-odds | 赔率类型、赔率快照、盘口变化、赔率曲线 |
| platform-ai | AI Provider 适配器、智能体、Prompt 模板、调用日志 |
| platform-report | 报告生成、报告审核、报告发布、命中统计预留 |
| platform-crawler | 数据采集任务、搜索服务适配器、外部数据标准化 |
| platform-admin | 管理端 REST API |
| platform-api | 用户端 REST API |

## 3. 依赖方向

```mermaid
flowchart LR
    Boot["platform-boot"] --> Admin["platform-admin"]
    Boot --> Api["platform-api"]
    Admin --> Auth["platform-auth"]
    Admin --> System["platform-system"]
    Admin --> Match["platform-match"]
    Admin --> Odds["platform-odds"]
    Admin --> Report["platform-report"]
    Api --> Match
    Api --> Odds
    Api --> Report
    Report --> AI["platform-ai"]
    Report --> Match
    Report --> Odds
    Crawler["platform-crawler"] --> Match
    Crawler --> Odds
    Crawler --> System
    Auth --> Common["platform-common"]
    System --> Common
    Match --> Common
    Odds --> Common
    AI --> Common
    Report --> Common
    Crawler --> Common
```

模块依赖必须单向流动，禁止形成循环依赖。

## 4. 包结构约定

每个业务模块按业务域组织：

```text
com.football.platform.match
├── application      应用服务、事务入口
├── domain           领域对象、枚举、领域规则
├── infrastructure   Mapper、外部适配、持久化实现
└── interfaces       模块内部 DTO、查询对象、事件对象
```

`platform-admin` 和 `platform-api` 只放控制器、请求 DTO、响应 DTO 和接口编排，不承载核心业务规则。

## 5. 关键后端约定

- 使用 Java 17、Spring Boot 3、MyBatis Plus、MySQL 8、Redis
- 使用构造函数注入，依赖字段声明为 `private final`
- 使用 `@ConfigurationProperties` 管理外部配置
- 使用 `@ControllerAdvice` 统一异常响应
- 使用 Bean Validation 校验请求参数
- 使用 Flyway 管理数据库迁移
- 管理端接口前缀为 `/admin`
- 用户端接口前缀为 `/api`

