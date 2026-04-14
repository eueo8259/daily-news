# Verification Guide

## Goal
- Define the default verification path for the current repository.
- Keep the evaluator path aligned with the current architecture.

## Current Architecture
- Backend collects official OpenAI and Anthropic articles directly.
- Backend returns the live collected list through `GET /api/articles`.
- Liked articles are stored in MySQL through `/api/articles/liked`.

## Database
- workdir: repository root
- local secret file:
  - copy `.env.example` to `.env`
  - set local-only MySQL credentials in `.env`
- start:
  - `docker compose up -d mysql`
- local connection shape:
  - host: `127.0.0.1`
  - port: `.env` -> `MYSQL_PORT`
  - database: `.env` -> `MYSQL_DATABASE`
  - username: `.env` -> `MYSQL_USERNAME`
  - password: `.env` -> `MYSQL_PASSWORD`

## Backend
- workdir: `backend/ai-daily-news`
- test/build:
  - `.\gradlew.bat test build`
- local run:
  - preferred:
    - `powershell -ExecutionPolicy Bypass -File .\scripts\run-local-app.ps1`
  - the script handles:
    - `.env` loading
    - `GRADLE_USER_HOME`
    - stale process cleanup
    - backend startup health checks

## Frontend
- workdir: `frontend`
- build:
  - `npm.cmd run build`
- local run:
  - preferred:
    - `powershell -ExecutionPolicy Bypass -File .\scripts\run-local-app.ps1`
  - the script handles frontend startup and health checks too

## UI Automation
- mocked e2e:
  - `npm.cmd run test:e2e`
- real backend smoke:
  - `npm.cmd run test:e2e:real`
  - this command now prepares Docker/MySQL and the backend before running the real Playwright smoke

## Runtime Checks
1. Run `powershell -ExecutionPolicy Bypass -File .\scripts\run-local-app.ps1`.
2. Confirm:
   - `GET http://127.0.0.1:8080/api/articles`
   - `GET http://127.0.0.1:8080/api/articles/liked`
3. Confirm:
   - `http://127.0.0.1:5173`

## Real Smoke Notes
- `npm.cmd run test:e2e:real` uses [run-real-e2e.ps1](C:/ai-daily-news/scripts/run-real-e2e.ps1).
- local app startup uses [run-local-app.ps1](C:/ai-daily-news/scripts/run-local-app.ps1).
- The script:
  - requires `.env`
  - starts Docker Desktop when the daemon is unavailable
  - runs `docker compose up -d mysql`
  - waits for MySQL health
  - starts backend `bootRun` with workspace-local `GRADLE_USER_HOME`
  - replaces stale unhealthy `8080` / `5173` runtime processes when needed
  - runs the real Playwright smoke after the runtime is ready

## Evaluator Evidence
- If backend and frontend both run, the strongest evidence is:
  1. MySQL is healthy
  2. backend responds on `8080`
  3. frontend responds on `5173`
  4. `/api/articles` returns recent official article data
  5. `/api/articles/liked` can store and return liked articles

## Notes
- Formatter and linter commands are not currently defined in the repository.
- If they are still missing, record that as an explicit limitation instead of silently skipping it.
