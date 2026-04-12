---
name: run-local-app
description: |
  Trigger when the user asks to run the local app, open the web UI, or execute the project and return the browser URL.
version: 2.0
---

# Run Local App Skill

## Goal
Run the backend and frontend for the current repository and return the URL the user can open right away.

## Context To Read First
1. [C:/ai-daily-news/docs/verification.md](C:/ai-daily-news/docs/verification.md)
2. [C:/ai-daily-news/AGENTS.md](C:/ai-daily-news/AGENTS.md)
3. Backend and frontend runtime config files
4. Optional local tool paths: [C:/ai-daily-news/.local/tool-paths.md](C:/ai-daily-news/.local/tool-paths.md)

## Current Runtime Model
- No database is required for the current article flow.
- Backend collects official OpenAI and Anthropic documents on request.
- Frontend only needs the backend `/api/articles` endpoint.

## Standard Flow
1. Check whether backend `8080` is already responding.
2. If backend is not running, start `backend/ai-daily-news` with `.\gradlew.bat bootRun`.
3. Check whether frontend `5173` is already responding.
4. If frontend is not running, start `frontend` with `npm.cmd run dev`.
5. Confirm both URLs respond.
6. Return the frontend URL first.

## Default Commands
- Backend:
  - workdir: `backend/ai-daily-news`
  - command: `.\gradlew.bat bootRun`
- Frontend:
  - workdir: `frontend`
  - command: `npm.cmd run dev`

## Verification Targets
- Backend health:
  - `http://127.0.0.1:8080/api/articles`
- Frontend:
  - `http://127.0.0.1:5173`

## Success Response
- Keep it short.
- Return the browser URL first:
  - [http://127.0.0.1:5173](http://127.0.0.1:5173)

## Failure Handling
- If backend fails, report the backend failure point and stop.
- If frontend fails, report the frontend failure point and stop.
- Do not mention MySQL or Docker unless the user explicitly asks about old runtime history.
