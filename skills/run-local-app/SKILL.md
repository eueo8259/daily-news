---
name: run-local-app
description: |
  Trigger when the user asks to run the local app, open the web UI, or execute the project and return the browser URL.
version: 3.0
---

# Run Local App Skill

## Goal
Run the backend and frontend for the current repository through one fixed script and return the URL the user can open right away.

## Context To Read First
1. [C:/ai-daily-news/docs/verification.md](C:/ai-daily-news/docs/verification.md)
2. [C:/ai-daily-news/AGENTS.md](C:/ai-daily-news/AGENTS.md)
3. Backend and frontend runtime config files
4. Optional local tool paths: [C:/ai-daily-news/.local/tool-paths.md](C:/ai-daily-news/.local/tool-paths.md)

## Current Runtime Model
- MySQL is required for liked-article persistence.
- Backend collects official OpenAI and Anthropic articles on request.
- Frontend needs both `/api/articles` and `/api/articles/liked`.
- Local secrets must come from `.env`, not from tracked files.
- The canonical entry point is [C:/ai-daily-news/scripts/run-local-app.ps1](C:/ai-daily-news/scripts/run-local-app.ps1).

## Standard Flow
1. Do not manually reassemble the runtime flow unless the script itself is broken.
2. Run [C:/ai-daily-news/scripts/run-local-app.ps1](C:/ai-daily-news/scripts/run-local-app.ps1) first.
3. The script is responsible for:
   - checking `.env`
   - resolving local tool paths
   - starting Docker Desktop if needed
   - waiting for Docker daemon
   - starting MySQL
   - waiting for MySQL health
   - setting backend env vars
   - forcing `GRADLE_USER_HOME` into the workspace
   - replacing stale `8080` / `5173` app processes when their health check fails
   - starting backend and frontend
   - waiting for all runtime URLs to respond
4. Only fall back to manual commands if the script fails, and report the script failure point first.

## Default Command
- workdir: repository root
- command:
  - `powershell -ExecutionPolicy Bypass -File .\scripts\run-local-app.ps1`

## Verification Targets
- MySQL:
  - `docker compose ps`
- Backend health:
  - `http://127.0.0.1:8080/api/articles`
  - `http://127.0.0.1:8080/api/articles/liked`
- Frontend:
  - `http://127.0.0.1:5173`

## Runtime Logs
- The script writes launch files and logs to:
  - `backend/ai-daily-news/build/run-local`
- If startup fails, check:
  - `backend/ai-daily-news/build/run-local/backend.log`
  - `backend/ai-daily-news/build/run-local/frontend.log`

## Success Response
- Keep it short.
- Return the browser URL first:
  - [http://127.0.0.1:5173](http://127.0.0.1:5173)

## Failure Handling
- If MySQL fails, report the MySQL failure point and stop.
- If backend fails, report the backend failure point and stop.
- If frontend fails, report the frontend failure point and stop.
- If the script fails, treat that as the primary failure source and report the exact failing stage before attempting manual recovery.
