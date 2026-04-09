# Evaluation Research

## Inputs Reviewed
- Planner Documents:
  - `docs/planner/research.md`
  - `docs/planner/plan.md`
- Generator Documents:
  - `docs/generator/research.md`
  - `docs/generator/plan.md`
  - `docs/generator/execution.md`
  - `docs/generator/issue-article-collection-flow.md`
- Code Changes Reviewed:
  - `backend/ai-daily-news/src/main/java/aidailynews/backend/config/RssProperties.java`
  - `backend/ai-daily-news/src/main/java/aidailynews/backend/rss/RssCollector.java`
  - `backend/ai-daily-news/src/main/resources/application.yml`
  - `backend/ai-daily-news/src/test/java/aidailynews/backend/config/RssPropertiesTest.java`
  - `backend/ai-daily-news/src/test/java/aidailynews/backend/rss/RssCollectorTest.java`
- Test Results Reviewed:
  - `.\gradlew.bat test build`
  - `TEST-aidailynews.backend.config.RssPropertiesTest.xml`
  - `TEST-aidailynews.backend.rss.RssCollectorTest.xml`
- Build Results Reviewed:
  - `.\gradlew.bat test build`

## Requirement Alignment
- Stated Requirements:
  - 플래너 1순위 기능의 선행 조건인 아티클 수집 및 선별 공급 흐름을 구현 가능 상태로 정리한다.
  - 공식 출처와 교육적 해설 출처를 우선하는 초기 수집 채널을 정의한다.
  - 수집 흐름을 안정화하고 후속 목록 노출 구현이 가능하도록 검증 근거를 남긴다.
- Scope Alignment:
  - 실제 변경은 RSS 설정 구조화, 수집기 보강, 초기 피드 재정의, 관련 테스트 추가에 집중됐다.
  - 프런트 목록 화면이나 저장 기능은 건드리지 않아 현재 plan의 제외 범위를 지켰다.
- Constraint Alignment:
  - 비-RSS 확장 포인트는 실제 구현이 아니라 설정 포인트로만 남겼다.
  - HTML 파서나 외부 API 수집기로 범위를 확장하지 않았다.

## Planner vs Generator Gaps
- Planner Commitments:
  - 수집 소스 정의 정리
  - RSS/Atom 기반 1차 채널 정리
  - 아티클 수집 및 저장 흐름 검증
  - 비-RSS 확장 포인트 구분
  - 선별 흐름 후속 연결 가능 상태 확보
- Generator Output Summary:
  - `feeds`를 구조화된 `FeedSource`로 전환
  - RSS/HTML 타입과 tier 메타데이터 도입
  - 비-RSS 스킵, 피드별 실패 격리, RSS/Atom 파싱 유지
  - 수집기 및 설정 테스트 추가
- Missing Items:
  - 실제 외부 RSS를 사용한 수동 검증 근거는 없다.
  - 수집 결과 저장과 선별 결과 생성의 end-to-end 재현 근거는 기존 서비스 테스트 재실행 외 새 근거가 추가되지는 않았다.
- Conflicting Items:
  - `docs/generator/execution.md`는 최종 상태를 `완료`로 기록했지만, 수동 검증 부재로 인해 공급 흐름 복구의 실환경 근거는 제한적이다.

## Verification Evidence
- Test Evidence:
  - `.\gradlew.bat test build` 성공
  - `RssPropertiesTest` 통과
  - `RssCollectorTest` 통과
  - 기존 `DailyDigestServiceTest` 포함 전체 백엔드 테스트 결과 존재
- Build Evidence:
  - `.\gradlew.bat test build` 성공
- Missing Verification:
  - formatter 명령 미구성
  - linter 명령 미구성
  - 외부 네트워크를 사용하는 수동 검증 미수행
  - 실제 수집 → 저장 → 선별 결과 증가를 확인하는 런타임 검증 근거 부족

## Code Quality Evidence
- Web Design Evidence:
  - 이번 작업에는 UI 변경이 없다.
- Code Quality Evidence:
  - `RssProperties`에 타입과 우선순위 메타데이터를 분리해 설정 의미가 선명해졌다.
  - `RssCollector`는 피드 단위 실패 격리와 비-RSS 스킵으로 안정성이 좋아졌다.
  - 테스트는 구조 설정과 수집기 파싱/격리 동작을 반복 검증 가능하게 만든다.
- Score Justification:
  - 가독성과 유지보수성은 좋아졌지만, 실제 런타임 흐름의 검증 공백 때문에 신뢰성과 완결성은 만점으로 보기 어렵다.

## Open Issues
- Blocking Candidates:
  - 없음
- Non-blocking Candidates:
  - 외부 RSS 실환경 수동 검증 부재
  - formatter/linter 미구성
  - `tier` 메타데이터가 아직 선별 로직에는 연결되지 않음
- Insufficient Evidence:
  - 실제 저장된 기사 수 증가와 `isSelected` 생성이 이번 변경 기준에서 직접 재현됐다는 근거
