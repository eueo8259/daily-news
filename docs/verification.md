# Verification Guide

## 목적
- 이 문서는 저장소의 표준 검증 절차를 정의한다.
- 구현자와 evaluator는 아래 순서와 기준을 우선 적용한다.

## 기본 원칙
- formatter, linter, test, build를 우선 수행한다.
- UI 변경이 있으면 브라우저 자동화 검증 또는 수동 검증을 추가한다.
- 실행할 수 없는 항목은 이유와 대체 근거를 반드시 기록한다.

## 백엔드
- 작업 디렉터리: `backend/ai-daily-news`
- test/build:
  - `.\gradlew.bat test build`
- 서버 실행:
  - `.\gradlew.bat bootRun`

## 프런트엔드
- 작업 디렉터리: `frontend`
- formatter:
  - 별도 명령이 없으면 미구성으로 기록한다.
- linter:
  - 별도 명령이 없으면 미구성으로 기록한다.
- build:
  - `npm.cmd run build`
- 개발 서버:
  - `npm.cmd run dev`

## UI 자동 검증
- 작업 디렉터리: `frontend`
- E2E 실행:
  - `npm.cmd run test:e2e`
- 디버그 실행:
  - `npm.cmd run test:e2e:headed`
- 리포트 확인:
  - `npm.cmd run test:e2e:report`

## 기본 UI 체크포인트
- 메인 진입 시 선별된 아티클 목록이 보인다.
- 저장 버튼 클릭 시 저장 목록에 반영된다.
- 저장 해제 시 저장 목록에서 제거된다.
- API 오류 시 사용자에게 에러 문구가 보인다.
- 모바일 폭에서 저장 목록과 메인 목록이 모두 접근 가능하다.

## evaluator 기준
- 코드 변경만으로 판정하지 않는다.
- UI 변경이 있으면 브라우저 자동화 결과 또는 수동 검증 결과를 근거로 반영한다.
- 자동화가 가능한 환경이면 브라우저 실행 결과를 우선 근거로 사용한다.
