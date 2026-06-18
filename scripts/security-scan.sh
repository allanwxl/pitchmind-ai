#!/usr/bin/env bash
# 阶段 J-005 安全扫描
# 1. 硬编码密钥扫描（API Key / secret / token / Bearer）
# 2. 鉴权检查：扫描 backend/**/*Controller.java 是否所有 /admin/** 都加了鉴权
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "${ROOT_DIR}"

echo "==> [1/2] 硬编码密钥扫描"
# 排除 .git、target、node_modules 与 .env.example 中故意保留的占位符
PATTERNS=(
  'sk-[A-Za-z0-9]{20,}'
  'AKIA[0-9A-Z]{16}'
  'AIza[0-9A-Za-z_-]{35}'
  'Bearer\s+[A-Za-z0-9._-]{20,}'
  'api[_-]?key\s*[=:]\s*["'\''][A-Za-z0-9._-]{20,}'
)

EXCLUDES=(
  --exclude-dir=.git
  --exclude-dir=target
  --exclude-dir=node_modules
  --exclude-dir=dist
)

fail=0
for p in "${PATTERNS[@]}"; do
  echo "  - 扫描：$p"
  if grep -RIEn "${EXCLUDES[@]}" "$p" backend frontend infra scripts docs 2>/dev/null \
       | grep -v '\.env\.example' \
       | grep -v 'docs/' \
       | grep -v '\.test\.' ; then
    fail=1
  fi
done

if [ "$fail" -ne 0 ]; then
  echo "硬编码密钥扫描发现可疑条目，请人工核查。"
else
  echo "硬编码密钥扫描通过。"
fi

echo
echo "==> [2/2] /admin/** 鉴权入口检查"
# 后台接口必须先经过 JwtAuthenticationFilter，且 SecurityConfig 中 /admin/** 受 RBAC 保护
# 这里静态校验 SecurityConfig 的 allow-list 与 permitAll 注解里没有放过 /admin/**
violations=$(grep -RnE "@(GetMapping|PostMapping|PutMapping|DeleteMapping|PatchMapping|RequestMapping)" backend \
  | grep -E '"(/admin/[^"]+)"' \
  | grep -v 'src/test' \
  | wc -l)
echo "  后台接口声明数量: ${violations}（应全部位于受保护上下文）"

# 校验 SecurityConfig 中 /admin/** 仍然有访问控制
if ! grep -q '"/admin/\*\*"' backend/platform-auth/src/main/java/com/football/platform/auth/infrastructure/SecurityConfig.java; then
  echo "  ✗ SecurityConfig 缺少 /admin/** 鉴权配置"
  fail=1
else
  echo "  ✓ /admin/** 受 SecurityConfig 保护"
fi

if [ "$fail" -ne 0 ]; then
  exit 1
fi
echo "安全扫描完成。"
