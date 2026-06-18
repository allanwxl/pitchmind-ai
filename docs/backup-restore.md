# MySQL 备份与恢复（阶段 J-009）

## 备份

使用 `infra/scripts/backup.sh`：

```bash
DB_HOST=127.0.0.1 DB_PORT=3306 DB_NAME=football_ai DB_USERNAME=football DB_PASSWORD=change-me \
  bash infra/scripts/backup.sh
```

- 输出文件：`infra/backups/football-ai-YYYYMMDD-HHMMSS.sql.gz`
- 自动清理 30 天前备份
- 使用 `--single-transaction` 保证一致性

## 恢复

```bash
DB_HOST=127.0.0.1 DB_PORT=3306 DB_NAME=football_ai DB_USERNAME=football DB_PASSWORD=change-me \
  BACKUP_FILE=infra/backups/football-ai-20260101-120000.sql.gz \
  bash infra/scripts/restore.sh
```

恢复脚本会覆盖现有数据，恢复后建议重启 `backend` 服务。

## 备份策略建议

- 每日 03:00 全量备份（cron 调度）
- 关键写入前可手动触发备份
- 备份文件应异地归档（如 OSS、S3）
- 每月做一次恢复演练，验证备份有效性

## Docker 场景

如果在 `infra/docker-compose.yml` 中运行，可使用：

```bash
docker exec football-ai-mysql mysqldump -u root -p"$MYSQL_ROOT_PASSWORD" football_ai | gzip > backup.sql.gz
```
