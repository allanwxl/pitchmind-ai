#!/usr/bin/env bash
# 本地等价 CI 校验脚本
# 校验 mvn test + npm run build，与 .github/workflows/ci.yml 等价
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "${ROOT_DIR}"

echo "==> [backend] mvn test"
mvn -q -f backend/pom.xml test

echo "==> [backend] mvn -DskipTests package"
mvn -q -f backend/pom.xml -DskipTests package

echo "==> [frontend] npm install"
cd frontend
npm install --no-audit --no-fund

echo "==> [frontend] npm run build"
npm run build

echo "CI 本地校验通过"
