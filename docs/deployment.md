# 部署与联调说明

## 1. 前置条件

- Docker 和 Docker Compose
- 可访问外部 AI 服务商时，再配置真实 AI Provider

当前 Compose 会启动：

- MySQL 8
- Redis
- MinIO
- Spring Boot 后端
- Nginx 前端

## 2. 环境变量

复制环境变量模板：

```bash
cp infra/.env.example infra/.env
```

生产环境必须修改：

- `MYSQL_ROOT_PASSWORD`
- `MYSQL_PASSWORD`
- `REDIS_PASSWORD`
- `MINIO_ROOT_PASSWORD`
- `PLATFORM_CRYPTO_SECRET`
- `PLATFORM_JWT_SECRET`

## 3. 一键启动

```bash
cd infra
docker compose --env-file .env up -d --build
```

启动后访问：

- 前端用户端：`http://localhost:5173/`
- 管理后台：`http://localhost:5173/admin/login`
- 后端健康检查：`http://localhost:8080/actuator/health`
- MinIO 控制台：`http://localhost:9001`

初始化后台账号：

- 用户名默认为 `admin`
- 请在首次部署后立即修改管理员密码，不要在公网环境使用示例密码或弱密码。

## 4. 查看日志

```bash
cd infra
docker compose logs -f backend
docker compose logs -f frontend
```

## 5. 冒烟测试

启动完成后，在项目根目录执行：

```bash
BASE_URL=http://localhost:8080 ADMIN_PASSWORD=your-admin-password bash ./scripts/smoke-test.sh
```

脚本会验证：

- 后端健康检查
- 管理员登录
- 新增 AI 服务商
- 新增搜索服务商
- 新增比赛
- 录入赔率
- 用户端比赛列表
- 用户端赔率历史

脚本不会触发真实 AI 报告生成，因为这需要有效的 AI Provider API Key。

## 6. 常见问题

### 前端刷新 `/admin/login` 404

确认使用了 `frontend/nginx/default.conf`，其中 `location /` 必须配置：

```nginx
try_files $uri $uri/ /index.html;
```

### 前端接口请求失败

前端会请求 `/backend/admin/**` 和 `/backend/api/**`，Nginx 会转发到后端 `backend:8080`。

### Flyway 迁移失败

查看后端日志：

```bash
cd infra
docker compose logs backend
```

如果数据库已有旧结构，先确认数据是否可清理，再决定是否删除 volume：

```bash
docker compose down -v
```
