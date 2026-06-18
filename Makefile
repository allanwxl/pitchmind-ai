.PHONY: backend-build frontend-build build up down logs smoke

backend-build:
	mvn -q -f backend/pom.xml -DskipTests package

frontend-build:
	cd frontend && npm run build

build: backend-build frontend-build

up:
	cd infra && docker compose --env-file .env up -d --build

down:
	cd infra && docker compose --env-file .env down

logs:
	cd infra && docker compose --env-file .env logs -f

smoke:
	./scripts/smoke-test.sh

