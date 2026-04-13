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
- MySQL is required for liked-article persistence.
- Backend collects official OpenAI and Anthropic articles on request.
- Frontend needs both `/api/articles` and `/api/articles/liked`.
- Local secrets must come from `.env`, not from tracked files.

## Standard Flow
1. Confirm `.env` exists in the repository root.
2. If `.env` is missing, stop and tell the user to create it from `.env.example`.
3. Check whether MySQL is already running.
4. If MySQL is not running, start it from the repository root with `docker compose up -d mysql`.
5. Load `.env` into the shell before starting the backend.
6. Check whether backend `8080` is already responding.
7. If backend is not running, start `backend/ai-daily-news` with `.\gradlew.bat bootRun`.
8. Check whether frontend `5173` is already responding.
9. If frontend is not running, start `frontend` with `npm.cmd run dev`.
10. Confirm all URLs respond.
11. Return the frontend URL first.

## Default Commands
- MySQL:
  - workdir: repository root
  - command: `docker compose up -d mysql`
- Backend:
  - workdir: `backend/ai-daily-news`
  - command: `.\gradlew.bat bootRun`
- Frontend:
  - workdir: `frontend`
  - command: `npm.cmd run dev`

## Verification Targets
- MySQL:
  - `docker compose ps`
- Backend health:
  - `http://127.0.0.1:8080/api/articles`
  - `http://127.0.0.1:8080/api/articles/liked`
- Frontend:
  - `http://127.0.0.1:5173`

## Success Response
- Keep it short.
- Return the browser URL first:
  - [http://127.0.0.1:5173](http://127.0.0.1:5173)

## Failure Handling
- If MySQL fails, report the MySQL failure point and stop.
- If backend fails, report the backend failure point and stop.
- If frontend fails, report the frontend failure point and stop.
