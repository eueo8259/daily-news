# Verification Guide

## Goal
- Define the default verification path for the current repository.
- Keep the evaluator path aligned with the current architecture.

## Current Architecture
- Backend collects official OpenAI and Anthropic documents directly.
- Backend returns the collected list through `GET /api/articles`.
- No database, scheduler, or digest run is required for the current flow.

## Backend
- workdir: `backend/ai-daily-news`
- test/build:
  - `.\gradlew.bat test build`
- local run:
  - `.\gradlew.bat bootRun`

## Frontend
- workdir: `frontend`
- build:
  - `npm.cmd run build`
- local run:
  - `npm.cmd run dev`

## UI Automation
- mocked e2e:
  - `npm.cmd run test:e2e`
- real backend smoke:
  - `npm.cmd run test:e2e:real`

## Runtime Checks
1. Start backend.
2. Confirm:
   - `GET http://127.0.0.1:8080/api/articles`
3. Start frontend.
4. Confirm:
   - `http://127.0.0.1:5173`

## Evaluator Evidence
- If backend and frontend both run, the strongest evidence is:
  1. backend responds on `8080`
  2. frontend responds on `5173`
  3. `/api/articles` returns official document data

## Notes
- Formatter and linter commands are not currently defined in the repository.
- If they are still missing, record that as an explicit limitation instead of silently skipping it.
