# Evaluation Research

## 1. 평가 대상 요약
- 평가 대상은 선별된 아티클 목록 조회, 저장 목록 조회, 저장/저장 해제 API와 해당 프런트 연동을 포함한 generator 산출물이다.
- 이번 검증은 코드, 빌드, 백엔드 테스트, 그리고 Playwright 기반 브라우저 자동화까지 포함해 다시 수행했다.

## 2. planner 산출물 검토
- `docs/planner/research.md` 존재: 확인
- `docs/planner/plan.md` 존재: 확인
- 목표 / 범위 / 제약 / 완료 기준 / 검증 기준 요약:
  - AI 정보 과잉 문제를 줄이기 위한 MVP 정의
  - 선별된 정보 확인과 저장/학습 큐 구성 흐름 정의
  - 기술 구현 방식은 planner 범위에서 제외
- 모호한 부분:
  - 저장 기능의 영속 범위가 사용자별 저장인지 전역 저장인지 명시적으로 고정돼 있지 않다.

## 3. generator 산출물 검토
- `docs/generator/research.md` 존재: 확인
- `docs/generator/plan.md` 존재: 확인
- `docs/generator/execution.md` 존재: 확인
- 실제 구현 내용 요약:
  - `Article`에 `isSaved` 필드 추가
  - `ArticleRepository`에 저장 목록 조회 메서드 추가
  - `ArticleController`에 목록 조회/저장 목록 조회/저장/저장 해제 API 추가
  - 프런트 `App.tsx`를 서버 상태 기반 저장 흐름으로 수정
  - `frontend/src/vite-env.d.ts` 추가로 Vite 환경 변수 타입 문제 해결
- 계획 대비 차이점:
  - 저장 기능은 사용자별 저장이 아닌 전역 저장 상태로 구현됐다.
  - `출처`, `주제`, `난이도`는 여전히 응답 계층 파생 값이다.

## 4. 요구사항 대비 비교
- 충족된 항목:
  - 선별된 아티클 목록 조회 API
  - 저장 목록 조회 API
  - 저장/저장 해제 API
  - 프런트 저장 흐름의 서버 상태 전환
  - 백엔드 테스트/빌드 성공
  - 프런트 build 성공
  - 브라우저 자동화 기반 UI/UX 검증 성공
- 미충족 항목:
  - formatter 실행 결과 없음
  - linter 실행 결과 없음
- 불확실한 항목:
  - 브라우저 자동화는 mocked API를 사용하므로 실제 백엔드와 연결된 브라우저 통합 흐름은 별도 검증 여지가 남는다.

## 5. 테스트 및 검증 근거
- 테스트 수행 여부:
  - `backend/ai-daily-news`에서 `.\gradlew.bat test build` 재실행 결과 `BUILD SUCCESSFUL`
  - `ArticleControllerTest`는 목록 조회, 저장 목록 조회, 저장/저장 해제 응답을 검증한다.
- 빌드 결과:
  - 프런트 `npm.cmd run build` 성공 확인
- 정적 검사 결과:
  - formatter 명령은 저장소에서 확인되지 않았다.
  - `frontend/package.json`에 lint 스크립트가 없다.
- 브라우저 자동 검증 결과:
  - `frontend`에서 `npm.cmd run test:e2e` 실행
  - Chromium / mobile-chrome 기준 10개 테스트 전부 통과
  - 검증 시나리오:
    - 첫 화면에서 선별 목록과 저장 목록 노출
    - 저장 버튼 클릭 시 저장 목록 반영
    - 저장 해제 시 빈 상태 전환
    - API 오류 시 에러 문구 노출
    - 모바일 폭에서 두 패널 접근 가능
- 환경 제약:
  - 프런트 build와 Playwright는 샌드박스 내부에서 `spawn EPERM`이 발생했다.
  - 권한 상승 환경에서 동일 명령을 재실행해 성공을 확인했다.

## 6. 이슈 후보
- planner_issue 후보:
  - 저장 기능의 영속 범위 명확성 부족
- generator_issue 후보:
  - 없음
- shared_issue 후보:
  - 없음

## 7. 평가 메모
- 코드, 빌드, 백엔드 테스트, 브라우저 자동화 기준으로 blocking issue는 재현되지 않았다.
- 자동화가 mocked API를 사용하므로 실제 백엔드-프런트 브라우저 통합은 non-blocking 리스크로 분리하는 것이 적절하다.
- 최종 report에는 `pass`와 함께 자동화 범위/잔여 리스크를 함께 기록한다.
