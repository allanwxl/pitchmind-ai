#!/usr/bin/env bash
# 阶段 J-009 MySQL 恢复脚本
# 用法：
#   DB_HOST=127.0.0.1 DB_PORT=3306 DB_NAME=football_ai DB_USERNAME=football DB_PASSWORD=change-me \
#     BACKUP_FILE=infra/backups/football-ai-20260101-120000.sql.gz \
#     ./scripts/restore.sh
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"

: "${DB_HOST:=127.0.0.1}"
: "${DB_PORT:=3306}"
: "${DB_NAME:=football_ai}"
: "${DB_USERNAME:=root}"
: "${DB_PASSWORD:=}"
: "${BACKUP_FILE:=}"

if [ -z "${BACKUP_FILE}" ]; then
  echo "请指定 BACKUP_FILE 环境变量，例如：infra/backups/football-ai-20260101-120000.sql.gz"
  exit 1
fi

CANDIDATE="${ROOT_DIR}/${BACKUP_FILE}"
if [ ! -f "${CANDIDATE}" ]; then
  if [ -f "${BACKUP_FILE}" ]; then
    CANDIDATE="${BACKUP_FILE}"
  else
    echo "找不到备份文件：${BACKUP_FILE}"
    exit 1
  fi
fi

echo "即将恢复 ${DB_NAME}@${DB_HOST}:${DB_PORT} from ${CANDIDATE}"
echo "警告：此操作会覆盖现有数据。按 Ctrl+C 取消，否则等待 5 秒继续。"
sleep 5

if ! command -v mysql >/dev/null 2>&1; then
  echo "未检测到 mysql，请先安装 MySQL 客户端。"
  exit 1
fi

gunzip -c "${CANDIDATE}" | MYSQL_PWD="${DB_PASSWORD}" mysql \
  --host="${DB_HOST}" \
  --port="${DB_PORT}" \
  --user="${DB_USERNAME}" \
  --default-character-set=utf8mb4 \
  "${DB_NAME}"

echo "恢复完成。请重启 backend 服务。"
