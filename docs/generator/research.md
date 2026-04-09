# Implementation Research

## 1. 작업 맥락 요약
- 플래너 문서는 첫 버전을 `선별된 AI 아티클 목록`, `저장 기능`, `저장 목록 확인 기능`이 있는 최소형 서비스로 정의한다.
- evaluator 기준으로 문제가 된 부분은 로컬 저장소 기반 저장, 플래너 문서에 없는 임의 축소, 검증 누락 가능성이었다.

## 2. 관련 진입점
- 백엔드 사용자 진입점은 `backend/ai-daily-news/src/main/java/aidailynews/backend/api/ArticleController.java`다.
- 기존 선별 파이프라인 진입점은 `backend/ai-daily-news/src/main/java/aidailynews/backend/api/DigestController.java`와 `DailyDigestService`다.
- 프런트 사용자 진입점은 `frontend/src/App.tsx`다.

## 3. 관련 코드 구조
- `DailyDigestService`는 RSS 수집 후 AI 관련 기사에 `isAiRelated`, `isSelected`를 부여한다.
- `Article` 엔티티는 기존 선별 상태에 더해 저장 상태를 표현하는 `isSaved`를 가진다.
- `ArticleRepository`는 선별 목록 조회와 저장 목록 조회 메서드를 제공한다.
- `ArticleController`는 선별 목록 조회, 저장 목록 조회, 저장/저장 해제 API를 제공한다.
- 프런트 `App.tsx`는 백엔드 API를 호출해 선별 목록과 저장 목록을 렌더링한다.

## 4. 수정 지점
- `backend/ai-daily-news/src/main/java/aidailynews/backend/article/Article.java`
  저장 기능을 서비스 상태로 반영하기 위한 필드 추가
- `backend/ai-daily-news/src/main/java/aidailynews/backend/article/ArticleRepository.java`
  선별 목록과 저장 목록 조회 메서드 추가
- `backend/ai-daily-news/src/main/java/aidailynews/backend/api/ArticleController.java`
  목록 조회와 저장 상태 변경 API 구현
- `backend/ai-daily-news/src/test/java/aidailynews/backend/api/ArticleControllerTest.java`
  조회와 저장 API 검증
- `frontend/src/App.tsx`
  서버 상태 기준 저장 흐름 반영
- `frontend/src/styles.css`
  선별 목록과 저장 목록 UI 유지

## 5. 영향 범위
- `Article` 필드 추가로 SQLite 스키마 업데이트가 발생한다.
- 저장 상태는 서버 기준이 되므로 브라우저/기기별 로컬 편차 문제는 줄어든다.
- 백엔드 테스트와 빌드로 저장 API 회귀를 확인할 수 있다.
- 프런트 빌드는 여전히 Node/npm 경로가 확보되어야 한다.

## 6. 구현 시 주의사항
- 플래너 문서에 사용자별 저장 요구는 없으므로 이번 구현은 전역 저장 상태 기준이다.
- `출처`, `주제`, `난이도`는 여전히 응답 계층 파생이므로 기획 확정 전까지는 제한 사항으로 기록해야 한다.
- 선별 목록은 기존 파이프라인의 `isSelected`를 사용자 노출 기준으로 사용한다.
- 검증은 백엔드까지 완료했고, 프런트 검증 불가 사유는 명시적으로 남겨야 한다.

## 7. 불확실한 부분
- 저장 상태가 전역 상태인지 사용자별 상태인지 플래너 문서만으로는 확정되지 않는다.
- `주제`, `난이도 또는 대상 수준`의 분류 기준은 별도 기획 정책이 없다.
- `isSelected`를 실제 운영자 선별 결과로 볼지 자동 파이프라인 산출물로 볼지 후속 판단이 필요하다.

## 8. 결론
- 이번 리팩터링은 저장 기능을 백엔드 상태로 옮겨 evaluator가 지적한 핵심 이슈를 해소하고, 남은 불확실성은 limitation으로 분리하는 방향으로 정리한다.
