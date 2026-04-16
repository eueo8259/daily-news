# AGENTS.md

## 목적
이 저장소의 공통 작업 규칙을 정의한다. 상세 역할 규칙은 하위 `AGENTS.md`, `docs/*`, `skills/*`를 따른다.

## 기술 스택
- Backend: Spring Boot 3.5.x, Java 21, Spring Web, Spring Data JPA, MySQL
- Frontend: React 18, TypeScript 5, Vite 5
- Test: Playwright

## 디렉터리 구조
- `backend/ai-daily-news`: Spring Boot 프로젝트 루트
- `backend/.../presentation|application|domain|infrastructure`: 백엔드 계층
- `backend/.../resources`: `application.yml`
- `backend/.../test`: 백엔드 테스트
- `frontend/src`: React UI
- `frontend/tests/e2e`: Playwright 테스트
- `docs/planner`, `docs/generator`, `docs/evaluator`: 역할별 문서
- `skills`: 저장소 로컬 스킬
- `scripts`: 실행/검증 자동화 스크립트

## 아키텍처 규칙
- CRITICAL: 백엔드 계층(`presentation / application / domain / infrastructure`)을 유지한다.
- CRITICAL: 전체 아티클은 공식 HTML source를 live fetch 하며, MySQL에는 좋아요한 아티클만 저장한다.
- OpenAI / Anthropic 공식 HTML 수집 구조를 기준으로 이해한다. 사용하지 않는 RSS 전제를 다시 도입하지 않는다.
- API 계약, DB 스키마, 의존성, 보안/배포 설정 변경은 승인 없이 진행하지 않는다.

## 컨텍스트 로딩
1. 가장 가까운 `AGENTS.md`
2. 루트 `AGENTS.md`
3. 관련 `docs/*`
4. 관련 `skills/*`
5. 선택 사항: `.local/tool-paths.md`

## 기본 원칙
- `"구현하라"`는 명령 전에는 먼저 구현하지 않는다.
- 문서 요청이면 문서만, 계획 요청이면 계획만 수행한다.
- `docs/planner/*`, `docs/evaluator/*`는 명시 요청 없이는 수정하지 않는다.
- 관련 없는 파일은 수정하지 않는다.

## 개발 프로세스
- CRITICAL: 새 기능 구현 시 테스트를 먼저 작성하려고 시도하고, 최소한 변경을 검증하는 테스트를 반드시 추가/갱신한다.
- 커밋 메시지는 conventional commits 형식을 따른다.
- 구현 전 현재 코드, 데이터 흐름, API 계약을 먼저 읽고 이해한다.
- UI 변경 시 브라우저 자동화 또는 수동 검증을 반드시 수행한다.

## 승인 게이트
- DB 스키마 변경
- API 계약 변경
- 파일 5개 이상 수정
- 의존성 변경
- 배포/보안 변경

## Git 규칙
- 기본 PR base branch는 `develop`
- 사용자가 요청하지 않으면 `main`을 base로 쓰지 않는다.
- 브랜치명은 작업 성격에 맞춘다: `feature/...`, `refactor/...`, `chore/...`

## 검증 규칙
- 작업 완료 전 `formatter`, `linter`, `test`, `build` 수행
- UI 변경 시 브라우저 검증 필수
- 실패 시 수정하거나 실패 원인을 보고
- 상세 규칙은 [docs/verification.md](C:/ai-daily-news/docs/verification.md) 참고

## 진화 규칙
같은 실패가 2회 이상 반복되면 규칙 추가 또는 자동화를 우선 검토한다.
