#!/usr/bin/env bash
# 阶段 J-009 MySQL 备份脚本
# 使用 mysqldump 备份整个数据库，压缩后写入 backups/ 目录。
# 用法：
#   DB_HOST=127.0.0.1 DB_PORT=3306 DB_NAME=football_ai DB_USERNAME=football DB_PASSWORD=change-me \
#     ./scripts/backup.sh
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
BACKUP_DIR="${ROOT_DIR}/infra/backups"
TIMESTAMP=$(date +"%Y%m%d-%H%M%S")
BACKUP_FILE="${BACKUP_DIR}/football-ai-${TIMESTAMP}.sql.gz"

mkdir -p "${BACKUP_DIR}"

: "${DB_HOST:=127.0.0.1}"
: "${DB_PORT:=3306}"
: "${DB_NAME:=football_ai}"
: "${DB_USERNAME:=root}"
: "${DB_PASSWORD:=}"

if ! command -v mysqldump >/dev/null 2>&1; then
  echo "未检测到 mysqldump，请先安装 MySQL 客户端。"
  exit 1
fi

echo "开始备份 ${DB_NAME}@${DB_HOST}:${DB_PORT} -> ${BACKUP_FILE}"
MYSQL_PWD="${DB_PASSWORD}" mysqldump \
  --host="${DB_HOST}" \
  --port="${DB_PORT}" \
  --user="${DB_USERNAME}" \
  --single-transaction \
  --quick \
  --routines \
  --triggers \
  --events \
  --hex-blob \
  --default-character-set=utf8mb4 \
  "${DB_NAME}" | gzip > "${BACKUP_FILE}"

echo "备份完成：${BACKUP_FILE}"
echo "大小：$(du -h "${BACKUP_FILE}" | awk '{print $1}')"

# 清理 30 天前备份
find "${BACKUP_DIR}" -name "football-ai-*.sql.gz" -mtime +30 -delete || true
