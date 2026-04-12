# Generator Plan

## Objective
Refactor the app from `collect -> store -> filter -> select -> display` to `collect -> respond -> display`.

## Implementation Steps
1. Remove database-backed article storage.
2. Remove filter, selection, Discord, and scheduler flows.
3. Add a service that returns normalized official documents directly from the collector.
4. Keep `GET /api/articles` as the single backend entry point.
5. Simplify the frontend to render the full official document list.
6. Re-run backend test/build and frontend build/e2e checks.

## Acceptance Criteria
- `GET /api/articles` returns official OpenAI/Anthropic documents without database storage.
- The frontend shows the full returned list.
- No saved-state, digest-run, or selection-specific UI remains.
- Local runtime no longer depends on MySQL.
