# Verification Guide

## 목적
- 이 문서는 저장소에서 기본적으로 수행해야 할 검증 절차를 정의한다.
- evaluator가 같은 경로를 다시 따라갈 수 있도록 명령과 실행 조건을 함께 기록한다.

## 기본 원칙
- formatter, linter, test, build를 우선 수행한다.
- UI 변경이 있으면 브라우저 자동 검증 또는 수동 검증을 추가한다.
- 실행할 수 없는 항목은 이유와 대체 근거를 문서에 남긴다.

## 백엔드
- 작업 디렉터리: `backend/ai-daily-news`
- test/build:
  - `.\gradlew.bat test build`
- 서버 실행:
  - `.\gradlew.bat bootRun`

## 로컬 MySQL 준비
- 기본 `bootRun`은 `local` 프로필로 실행된다.
- 저장소 루트에서 `docker compose up -d mysql`로 로컬 MySQL을 먼저 띄운다.
- 기본 로컬 접속값:
  - host: `localhost`
  - port: `3307`
  - database: `ai_daily_news`
  - username: `root`
  - password: `root`
- 다른 MySQL을 쓰려면 아래 환경 변수를 주입한다.
  - `DB_HOST`
  - `DB_PORT`
  - `DB_NAME`
  - `DB_USERNAME`
  - `DB_PASSWORD`

## 프런트엔드
- 작업 디렉터리: `frontend`
- formatter:
  - 별도 명령이 없으면 미구축으로 기록한다.
- linter:
  - 별도 명령이 없으면 미구축으로 기록한다.
- build:
  - `npm.cmd run build`
- 개발 서버:
  - `npm.cmd run dev`

## UI 자동 검증
- 작업 디렉터리: `frontend`
- mocked E2E:
  - `npm.cmd run test:e2e`
- real backend smoke:
  - `npm.cmd run test:e2e:real`
- 헤드리스 이외 실행:
  - `npm.cmd run test:e2e:headed`
- 리포트 확인:
  - `npm.cmd run test:e2e:report`

## 기본 UI 체크리스트
- 메인 진입 시 선별된 아티클 목록이 보인다.
- 저장 버튼 클릭 후 저장 목록에 반영된다.
- 제거 후 저장 목록에서 사라진다.
- API 오류 시 사용자에게 오류 문구가 보인다.
- 모바일에서도 선별 목록과 저장 목록 모두 확인 가능하다.

## evaluator 기준
- 코드 변경만으로 완료 처리하지 않는다.
- UI 변경이 있으면 브라우저 자동화 또는 수동 검증 결과를 함께 남긴다.
- 실제 백엔드 연동 검증이 가능하면 mocked 검증과 분리해 증빙한다.
