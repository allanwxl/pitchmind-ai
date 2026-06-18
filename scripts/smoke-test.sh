#!/usr/bin/env bash
set -euo pipefail

BASE_URL="${BASE_URL:-http://localhost:8080}"
ADMIN_USERNAME="${ADMIN_USERNAME:-admin}"
: "${ADMIN_PASSWORD:?Please set ADMIN_PASSWORD for smoke test. Example: ADMIN_PASSWORD=your-password bash scripts/smoke-test.sh}"

echo "==> Health check: ${BASE_URL}/actuator/health"
curl -fsS "${BASE_URL}/actuator/health" >/dev/null

echo "==> Login as ${ADMIN_USERNAME}"
LOGIN_RESPONSE="$(curl -fsS -X POST "${BASE_URL}/admin/auth/login" \
  -H 'Content-Type: application/json' \
  -d "{\"username\":\"${ADMIN_USERNAME}\",\"password\":\"${ADMIN_PASSWORD}\"}")"

TOKEN="$(printf '%s' "${LOGIN_RESPONSE}" | sed -n 's/.*"token":"\([^"]*\)".*/\1/p')"
if [[ -z "${TOKEN}" ]]; then
  echo "Login response did not contain token"
  echo "${LOGIN_RESPONSE}"
  exit 1
fi

AUTH_HEADER="Authorization: Bearer ${TOKEN}"

echo "==> Create AI provider"
curl -fsS -X POST "${BASE_URL}/admin/ai/providers" \
  -H 'Content-Type: application/json' \
  -H "${AUTH_HEADER}" \
  -d '{
    "name": "Smoke OpenAI Compatible",
    "apiBaseUrl": "https://example.com/v1",
    "apiKey": "smoke-test-key",
    "modelName": "smoke-model",
    "temperature": 0.7,
    "maxTokens": 1024,
    "timeoutSeconds": 30,
    "priority": 100,
    "status": 0
  }' >/dev/null

echo "==> Create search provider"
curl -fsS -X POST "${BASE_URL}/admin/search/providers" \
  -H 'Content-Type: application/json' \
  -H "${AUTH_HEADER}" \
  -d '{
    "name": "Smoke Search",
    "apiUrl": "https://example.com/search",
    "apiKey": "smoke-search-key",
    "providerType": "news",
    "dailyLimit": 100,
    "priority": 100,
    "status": 0
  }' >/dev/null

echo "==> Create match"
MATCH_RESPONSE="$(curl -fsS -X POST "${BASE_URL}/admin/matches" \
  -H 'Content-Type: application/json' \
  -H "${AUTH_HEADER}" \
  -d '{
    "leagueName": "Smoke League",
    "season": "2026",
    "matchTime": "2026-06-18T20:00:00",
    "homeTeam": "Smoke Home",
    "awayTeam": "Smoke Away",
    "status": "scheduled"
  }')"

MATCH_ID="$(printf '%s' "${MATCH_RESPONSE}" | sed -n 's/.*"id":\([0-9][0-9]*\).*/\1/p')"
if [[ -z "${MATCH_ID}" ]]; then
  echo "Create match response did not contain id"
  echo "${MATCH_RESPONSE}"
  exit 1
fi

echo "==> Create odds for match ${MATCH_ID}"
curl -fsS -X POST "${BASE_URL}/admin/matches/${MATCH_ID}/odds" \
  -H 'Content-Type: application/json' \
  -H "${AUTH_HEADER}" \
  -d '{
    "oddsType": "win_draw_win",
    "homeWin": 1.85,
    "draw": 3.30,
    "awayWin": 4.20,
    "source": "smoke",
    "collectTime": "2026-06-17T12:00:00"
  }' >/dev/null

echo "==> Read public match list"
curl -fsS "${BASE_URL}/api/matches?page=1&pageSize=5&leagueName=Smoke" >/dev/null

echo "==> Read odds history"
curl -fsS "${BASE_URL}/api/matches/${MATCH_ID}/odds/history?oddsType=win_draw_win" >/dev/null

echo "Smoke test passed."
