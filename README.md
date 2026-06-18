# PitchMind AI

足球赛事数据分析与 AI 辅助预测平台

足球赛事数据分析与 AI 预测辅助平台，面向赛事数据、赔率走势、球队新闻、伤停信息、多智能体分析报告、命中率复盘与运营后台等场景。

> 本项目仅提供数据分析、概率推演和风险提示，不构成任何投注建议。

## 功能概览

- 管理员登录、RBAC 权限与操作审计
- AI 服务商、搜索服务商、外部数据源和智能体配置
- 比赛、球队、球员、伤停、新闻、赔率快照管理
- 手动或定时触发 AI 分析报告生成
- 报告审核、发布、合规过滤与用户端展示
- 命中率统计、偏差分析、AI 调用日志与成本观测
- Docker Compose 本地部署 MySQL、Redis、MinIO、后端和前端

## 技术栈

| 模块 | 技术 |
| --- | --- |
| 后端 | Java 17, Spring Boot 3.3, Maven, MyBatis-Plus, Flyway, Spring Security, JWT |
| 前端 | Vue 3, TypeScript, Vite, Pinia, Vue Router, Element Plus, ECharts |
| 基础设施 | Docker Compose, MySQL 8.4, Redis 7.4, MinIO, Nginx |

## 项目结构

```text
.
├── backend/                 Spring Boot 3 多模块后端工程
│   ├── platform-boot/       应用启动模块、配置、Flyway 迁移
│   ├── platform-admin/      管理端接口
│   ├── platform-api/        用户端接口
│   ├── platform-auth/       认证、JWT、RBAC
│   ├── platform-system/     服务商、数据源、模板、审计等系统配置
│   ├── platform-match/      赛事、球队、球员、新闻、伤停
│   ├── platform-odds/       赔率快照
│   ├── platform-ai/         AI 调用、路由、日志
│   ├── platform-report/     报告、命中率、合规与复盘
│   ├── platform-crawler/    采集任务与数据标准化
│   └── platform-common/     通用响应、异常、限流、追踪等能力
├── frontend/                Vue 3 前端工程
├── infra/                   Docker Compose、Nginx、备份恢复脚本
├── docs/                    架构、API、数据库、部署与阶段计划文档
├── scripts/                 本地 CI、冒烟测试、安全扫描脚本
├── Makefile                 常用命令封装
└── 需求文档
```

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.9+
- Node.js 20+
- npm 10+
- Docker Desktop 或 Docker Engine + Docker Compose

### 1. 准备本地环境变量

真实数据库密码、Redis 密码、JWT 密钥、AI API Key 等敏感信息不要写进源码文件，也不要提交到 Git。

```bash
cp infra/.env.example infra/.env
```

然后编辑 `infra/.env`，至少替换这些值：

```bash
MYSQL_ROOT_PASSWORD=change-me
MYSQL_PASSWORD=change-me
REDIS_PASSWORD=change-me
MINIO_ROOT_PASSWORD=change-me
PLATFORM_CRYPTO_SECRET=use-a-random-32-plus-char-secret
PLATFORM_JWT_SECRET=use-a-random-32-plus-char-secret
```

`infra/.env` 已被 `.gitignore` 忽略，仓库只应提交 `infra/.env.example` 这类示例文件。

### 2. 启动全量本地服务

```bash
make up
```

默认访问地址：

- 前端：http://localhost:5173
- 后端：http://localhost:8080
- Swagger UI：http://localhost:8080/swagger-ui
- MinIO Console：http://localhost:9001

查看日志：

```bash
make logs
```

停止服务：

```bash
make down
```

### 3. 本地分别运行

后端：

```bash
mvn -f backend/pom.xml spring-boot:run -pl platform-boot -am
```

前端：

```bash
cd frontend
npm install
npm run dev
```

### 4. 构建与测试

```bash
make build
```

或运行与 CI 接近的本地校验：

```bash
./scripts/ci-local.sh
```

安全扫描：

```bash
./scripts/security-scan.sh
```

## 配置说明

后端配置位于 `backend/platform-boot/src/main/resources/`：

- `application.yml`：通用配置
- `application-dev.yml`：本地开发配置，敏感项通过环境变量注入
- `application-docker.yml`：Docker Compose 场景配置

推荐通过环境变量覆盖以下配置：

```bash
DB_HOST=127.0.0.1
DB_PORT=3306
DB_NAME=football_ai
DB_USERNAME=football
DB_PASSWORD=change-me
REDIS_HOST=127.0.0.1
REDIS_PORT=6379
REDIS_PASSWORD=change-me
PLATFORM_CRYPTO_SECRET=use-a-random-32-plus-char-secret
PLATFORM_JWT_SECRET=use-a-random-32-plus-char-secret
```

AI 服务商和搜索服务商的 API Key 通过管理后台录入，后端会加密保存。不要把任何真实 API Key 写入 `application*.yml`、`.env.example`、README、文档或测试数据。

## 开源提交前检查

提交到 GitHub 前建议执行：

```bash
git status --short
./scripts/security-scan.sh
rg -n "sk-|AKIA|AIza|api[_-]?key|secret|password|token|jdbc:mysql|redis://" -S .
```

确认以下内容没有被提交：

- `.env`、`.env.*`，但保留 `.env.example`
- 数据库 dump、备份文件、SQLite/H2 本地数据库文件
- Java `target/`、前端 `dist/`、`node_modules/`
- IDE 工作区文件，如 `.idea/`、`.vscode/`
- 私钥、证书、keystore、SSH key、云厂商访问密钥
- 真实的 AI API Key、数据库密码、Redis 密码、JWT 密钥和加密密钥

如果敏感信息已经提交过，仅删除文件还不够，需要立即轮换泄露的密钥，并清理 Git 历史。

## 文档

- `docs/architecture.md`：总体架构、模块边界、数据流、部署方式
- `docs/backend-modules.md`：Spring Boot 多模块职责划分
- `docs/database-design.md`：核心数据表设计
- `docs/api-design.md`：管理端和用户端接口规划
- `docs/deployment.md`：Docker Compose 部署与联调说明
- `docs/security-checklist.md`：安全检查清单
- `docs/backup-restore.md`：数据库备份和恢复

## License

开源前请在仓库根目录补充 `LICENSE` 文件，并在这里声明许可证类型，例如 MIT、Apache-2.0 或 GPL-3.0。
