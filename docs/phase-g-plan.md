# 阶段 G：用户体系与商业化预留规划

本文档承接 `docs/next-task-breakdown.md` 中的阶段 G，目标是为产品补齐用户账号、注册登录、会员权益、收藏等基础设施。

## 1. 阶段目标

- 用户可注册、登录、查看个人信息
- 用户可收藏比赛
- 引入会员等级，控制报告与历史命中的访问范围
- 为后续订阅、专家方案、微信小程序预留接口契约

## 2. 当前状态

| 编号 | 状态 | 说明 |
| --- | --- | --- |
| G-001 | 已完成 | 已新增 `app_user`、`app_membership`、`app_user_favorite` 迁移；用户侧 JWT 复用 platform-auth 的 JwtTokenService（多 realm 用不同 subject 前缀） |
| G-002 | 已完成 | 用户端 `/api/auth/register`、`/api/auth/login`、`/api/auth/me` 接口；前端登录/注册/个人中心页 |
| G-003 | 已完成 | 用户端 `/api/favorites` 接口（POST/DELETE/GET）；前端比赛详情页收藏按钮 + 个人中心收藏列表 |
| G-004 | 已完成 | `app_membership` 表 + 等级权益（free / member / premium）；默认 free，运营可手动升级 |
| G-005 | 已完成 | `/api/matches/{id}/report` 根据等级返回完整版 / 摘要版；前端按权益提示升级 |
| G-006 | 待后续 | 订阅订单表后续阶段接入，阶段 G 仅在 `app_user` 与 `app_membership` 预留字段 |
| G-007 | 待后续 | 专家方案表依赖运营业务，阶段 G 仅记录在路线图 |
| G-008 | 待后续 | 微信公众号接入，留待后续阶段 |
| G-009 | 待后续 | 小程序接口复用当前 `/api/**`，仅记录约定 |

## 3. 实施包划分

### 3.1 G-P1：用户账号基础设施

落地任务：G-001。

`app_user` 表设计：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | bigint | 主键 |
| username | varchar(64) | 登录名（可空，支持手机号/邮箱登录） |
| email | varchar(128) | 邮箱 |
| phone | varchar(32) | 手机号 |
| password_hash | varchar(255) | BCrypt |
| nickname | varchar(64) | 昵称 |
| avatar_url | varchar(512) | 头像 |
| wechat_openid | varchar(128) | 微信 openid 预留 |
| status | tinyint | 1=启用，0=禁用 |
| last_login_at | datetime | 上次登录 |
| last_login_ip | varchar(64) | 上次登录 IP |
| created_at/updated_at/deleted | - | 通用字段 |

唯一约束：`(email)`、`(phone)` 单独唯一；`username` 唯一。

`app_membership` 表：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | bigint | 主键 |
| user_id | bigint | 用户 |
| level | varchar(16) | free / member / premium |
| start_at | datetime | 起始时间 |
| expire_at | datetime | 到期时间（null = 长期） |
| source | varchar(32) | manual / payment / promo |
| remark | varchar(255) | 备注 |
| created_at/updated_at/deleted | - | 通用字段 |

`app_user_favorite` 表：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| id | bigint | 主键 |
| user_id | bigint | 用户 |
| match_id | bigint | 比赛 |
| created_at | datetime | 收藏时间 |
| deleted | tinyint | 逻辑删除 |

唯一约束：`(user_id, match_id)`。

### 3.2 G-P2：用户登录注册

落地任务：G-002。

实现：

- `UserAuthenticationService`：注册（密码 BCrypt 加密）、登录（密码校验、签发 JWT）、当前用户信息查询
- `UserJwtAuthenticationFilter`：复用 platform-auth 的 JwtTokenService，通过 token 前缀区分用户与管理员
- `/api/auth/register`、`/api/auth/login`、`/api/auth/me`

### 3.3 G-P3：用户收藏

落地任务：G-003。

实现：

- `UserFavoriteApplicationService`：收藏、取消收藏、列表
- `/api/favorites` 增/删/查

### 3.4 G-P4：会员等级与权益

落地任务：G-004。

实现：

- `UserMembershipService`：查询当前有效会员等级
- 默认 free；运营可手动在后台升级（留 G-006 接口）

### 3.5 G-P5：报告访问权限

落地任务：G-005。

实现：

- `ReportAccessControlService`：根据用户等级返回 `ReportResponse` 完整版 / 摘要版
- free：仅返回内容摘要 + 概率卡片 + 风险标签
- member：返回全部内容
- premium：返回全部内容 + 历史命中摘要

## 4. 后续 P3 任务

- G-006：订阅订单表与支付集成
- G-007：专家方案表
- G-008：微信公众号接入（消息模板、报告推送）
- G-009：小程序接口复用

## 5. 阶段 G 总体验收清单

- `app_user`、`app_membership`、`app_user_favorite` 表迁移成功
- 用户可注册、登录、查看个人信息
- 用户可收藏比赛、取消收藏、查看收藏列表
- 用户等级在 `free` 时只看到报告摘要，`member` 看到完整版
- 前端有用户端登录页、个人中心、收藏入口
- `mvn -q -f backend/pom.xml -DskipTests package` 通过
- `cd frontend && npm run build` 通过