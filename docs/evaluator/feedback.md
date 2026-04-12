# Feedback

## Rework Target
- `generator`

## Required Fixes
1. `run-local-app` 기준의 로컬 실행 경로를 실제로 끝까지 성공시켜라.
2. `docker compose up -d mysql -> .\gradlew.bat bootRun -> POST /api/digest/run -> GET /api/articles` 실행 근거를 남겨라.
3. 실제로 수집된 결과가 요구한 source 범위와 맞는지 확인 가능한 증빙을 남겨라.

## Recommended Fixes
1. “official docs only”가 목표라면 현재 feed URL 구성이 그 해석과 맞는지 다시 정리하라.
2. 실행 문서와 실제 런타임 전제를 더 가깝게 맞춰라.

## Re-evaluation Conditions
- successful local DB startup evidence
- successful backend runtime evidence
- successful digest collection evidence
- `/api/articles` result evidence after collection
