# Implementation Research

## 1. 작업 맥락 요약
- 플래너의 1순위 기능은 표면적으로는 `선별된 아티클 목록 실제 노출`이지만, 이를 구현하려면 먼저 목록의 재료가 되는 아티클을 안정적으로 가져오는 흐름이 살아 있어야 한다.
- 현재 코드베이스에는 RSS 기반 아티클 수집과 선별 파이프라인이 이미 존재하므로, 1순위 기능의 실제 구현 시작점은 `아티클을 어디서 어떻게 가져올지 정의하고, 가져오고, 그 다음 선별 결과를 노출하는 흐름`으로 해석하는 것이 자연스럽다.

## 2. 관련 진입점
- 수집 진입점은 `backend/ai-daily-news/src/main/java/aidailynews/backend/rss/RssCollector.java`다.
- 수집 결과 저장 및 선별 진입점은 `backend/ai-daily-news/src/main/java/aidailynews/backend/digest/DailyDigestService.java`다.
- 현재 수동 실행 진입점은 `backend/ai-daily-news/src/main/java/aidailynews/backend/api/DigestController.java`다.
- 프런트 사용자 진입점은 `frontend/src/App.tsx`지만, 아직 실제 아티클 목록을 소비하지 않는다.

## 3. 관련 코드 구조
- `RssProperties`는 현재 RSS 피드 목록을 설정으로 받는다.
- `RssCollector`는 RSS/Atom 피드를 읽어 `RssArticle` 목록으로 변환한다.
- `DailyDigestService`는 수집한 아티클을 저장하고, AI 관련 여부 필터링 후 `ArticleSelectionService`로 선별 기사(`isSelected`)를 만든다.
- `ArticleSelectionService`는 발행일 기준 상위 기사를 고르는 단순 규칙을 가진다.
- 현재 `ArticleRepository`에는 목록 노출을 위한 조회 메서드가 없고, 프런트는 목록 렌더링이 없다.

## 4. 1순위 기능에 대한 구현 관점 해석
- 지금 단계의 핵심은 먼저 `선별 리스트를 보여주는 화면`이 아니라 `보여줄 리스트가 실제로 생기도록 아티클 공급 흐름을 정리`하는 것이다.
- 따라서 구현 순서는 아래가 적절하다.
- 어떤 출처에서 아티클을 가져올지 정리한다.
- 가져온 아티클이 DB에 저장되도록 한다.
- 저장된 아티클 중 어떤 기준으로 선별할지 연결한다.
- 마지막에 선별 결과를 사용자 화면으로 노출한다.
- 플래너 문서의 `초기 수집 방향`과 현재 RSS 구조가 직접 연결되는 단계다.

## 5. 수정 지점 후보
- `backend/ai-daily-news/src/main/resources/application.yml`
  현재 수집 소스와 DB 설정이 정의돼 있다. 사용자 메모 기준으로 MySQL 사용은 참고사항이며, 이번 기능에서는 수집 소스 정의가 더 직접적이다.
- `backend/ai-daily-news/src/main/java/aidailynews/backend/config/RssProperties.java`
  수집 소스 정의 구조 변경 여부 검토 대상이다.
- `backend/ai-daily-news/src/main/java/aidailynews/backend/rss/RssCollector.java`
  수집 방식과 실패 처리, RSS/Atom 파싱 흐름의 직접 수정 대상이다.
- `backend/ai-daily-news/src/main/java/aidailynews/backend/digest/DailyDigestService.java`
  수집 → 저장 → 필터링 → 선별 흐름 연결의 중심이다.
- `backend/ai-daily-news/src/test/java/...`
  수집/선별 흐름 회귀 테스트 추가 후보가 된다.

## 6. 영향 범위
- 1순위 기능을 이 해석으로 구현하면 첫 단계는 백엔드 중심 작업이 된다.
- 프런트 목록 노출은 이 단계의 후반 또는 다음 단계가 될 수 있다.
- 수집 소스와 선별 기준이 안정되지 않으면 프런트에서 보여줄 목록 품질도 불안정하다.
- DB는 앞으로 MySQL을 사용한다고 했으므로, 이번 설계 해석은 `저장소 종류와 무관하게 수집 데이터가 적재되고 선별 흐름이 유지되는지`에 초점을 맞춰야 한다.

## 7. 구현 시 주의사항
- 플래너는 `소수의 신뢰도 높은 출처`, `공식 출처`, `교육적 해설 출처 우선`을 요구하므로, 수집 단계에서 이 방향을 벗어나면 안 된다.
- 1순위 기능 구현이라고 해서 저장 기능이나 개인화 기능까지 확장하면 범위 초과다.
- MySQL 사용은 참고사항이지만, 이번 문서에서는 DB 마이그레이션 자체를 목표로 삼지 않는다.
- 현재 수집 구조는 RSS 중심이므로, RSS로 충분한지/부족한지는 limitation 또는 후속 과제로 남겨야 한다.

## 8. 불확실한 부분
- 현재 planner 문서에는 RSS 외 수집 수단의 우선순위가 정의되어 있지 않다.
- 선별 기준은 현재 `publishedAt` 중심 단순 규칙인데, 이것이 플래너의 “학습에 필요한 정보 선별” 요구를 얼마나 충족하는지는 추가 판단이 필요하다.
- MySQL 전환이 실제 설정 파일에 반영된 정도는 이번 범위에서 직접 확인하지 않았다.

## 9. 결론
- 1순위 기능 구현 착수는 `수집 소스 정의 → 아티클 가져오기 → 저장 → 선별 결과 생성`을 우선 정리하는 백엔드 중심 단계로 보는 것이 맞고, 목록 노출 UI는 그 결과를 소비하는 다음 단계로 이어져야 한다.
