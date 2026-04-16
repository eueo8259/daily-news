# Plan

## 1. 구현 목표
- 플래너 문서 기준 다음 우선순위인 `읽을 가치 판단 보강`을 현재 기사 보드 구조에 맞게 구현한다.
- 목표는 사용자가 카드만 보고도 `지금 읽을 글인지`, `나중에 저장만 할 글인지`를 더 빠르게 판단하게 만드는 것이다.

## 2. 구현 범위 (In Scope)
- source별 카드 판단 정보를 개선한다.
- Anthropic source의 summary / excerpt 품질을 높인다.
- OpenAI source는 summary 강제 대신 메타 정보 위계를 개선한다.
- 대표 기사와 일반 카드의 정보 위계를 조정한다.
- source별 fallback 규칙을 정리한다.
- 기존 `All articles / Liked articles` 구조와 좋아요 저장 기능은 유지한다.

## 3. 제외 범위 (Out of Scope)
- 수집 source 추가
- 추천 알고리즘 고도화
- 사용자별 개인화
- 메모/진도/통계 기능
- 전체 기사 DB 저장 구조로 변경
- API 라우트의 대폭 변경

## 4. 수정 대상 후보

### 백엔드
- [OfficialHtmlCollector.java](C:/ai-daily-news/backend/ai-daily-news/src/main/java/aidailynews/backend/infrastructure/collection/OfficialHtmlCollector.java)
  - source별 메타데이터 추출 규칙 보강
- [CollectedArticle.java](C:/ai-daily-news/backend/ai-daily-news/src/main/java/aidailynews/backend/infrastructure/collection/CollectedArticle.java)
  - 카드 판단에 필요한 메타데이터 유지
- [OfficialArticleService.java](C:/ai-daily-news/backend/ai-daily-news/src/main/java/aidailynews/backend/application/article/OfficialArticleService.java)
  - source별 정제/fallback 규칙 정리
- [ArticleCardResponse.java](C:/ai-daily-news/backend/ai-daily-news/src/main/java/aidailynews/backend/presentation/article/dto/ArticleCardResponse.java)
  - 프런트에 내려줄 카드 정보 구조 점검

### 프런트엔드
- [App.tsx](C:/ai-daily-news/frontend/src/App.tsx)
  - 대표 기사/일반 카드의 정보 위계 조정
- [styles.css](C:/ai-daily-news/frontend/src/styles.css)
  - 카드 내 summary/보조 정보 가독성 정리

## 5. 구현 단계

### Step 1. source별 수집 데이터 확인
- OpenAI / Anthropic 목록 페이지에서 어떤 카드 메타데이터를 실제로 얻을 수 있는지 확인한다.
- 목록 페이지 수준에서 추출 가능한 텍스트와 상세 페이지까지 내려가야 하는 텍스트를 구분한다.
- source별 차이를 분리한다.
  - Anthropic: 목록 summary/excerpt 활용 가능
  - OpenAI: summary보다 제목/날짜/카테고리 메타 중심

### Step 2. source별 추출 규칙 보강
- Anthropic collector에서는 카드 설명문 또는 요약문을 우선 추출한다.
- OpenAI collector에서는 제목/날짜/카테고리 메타가 더 안정적으로 내려오도록 정리한다.
- 불필요한 메타 텍스트, 중복 텍스트, 장식 텍스트는 제거한다.

### Step 3. application fallback 규칙 정리
- Anthropic summary가 비어 있으면 어떤 fallback을 쓸지 정한다.
- OpenAI는 summary 강제 대신 메타 정보 중심으로 카드를 구성한다.
- meaningless fallback 문구를 그대로 노출하지 않도록 규칙을 정리한다.
- 최근 6개월 필터, provider/contentType 분류는 그대로 유지한다.

### Step 4. 카드 위계 조정
- 대표 기사에서는 `왜 먼저 읽을 만한지`를 판단할 수 있도록 source별 판단 정보 가독성을 높인다.
- Anthropic 카드는 짧은 설명문을 활용한다.
- OpenAI 카드는 메타 정보와 제목 위계를 더 명확히 한다.
- 일반 카드에서도 제목만 보지 않도록 판단 정보가 보이게 한다.

### Step 5. 좋아요 흐름 유지 확인
- 정보 보강 후에도 좋아요 저장/조회/삭제 동작이 그대로 유지되는지 확인한다.
- `Liked articles` 화면도 같은 카드 구조를 유지하는지 점검한다.

## 6. 완료 기준
- `/api/articles` 응답이 source별 특성에 맞는 판단 정보를 제공한다.
- Anthropic source는 summary/excerpt 품질이 이전보다 안정적으로 포함된다.
- OpenAI source는 summary 강제 없이도 제목 외 메타 정보로 읽기 판단이 가능해진다.
- `No summary available.` 같은 무의미한 문구 의존이 줄어든다.
- `All articles / Liked articles`와 좋아요 API는 기존처럼 정상 동작한다.

## 7. 검증 계획
- 백엔드
  - `.\gradlew.bat test build`
- 프런트
  - `npm.cmd run build`
  - `npm.cmd run test:e2e`
- 런타임
  - [http://127.0.0.1:8080/api/articles](http://127.0.0.1:8080/api/articles)에서 source별 메타데이터 품질 확인
  - [http://127.0.0.1:5173](http://127.0.0.1:5173)에서 카드 정보 위계 수동 확인

## 8. 예상 리스크
- 공식 사이트 HTML 구조가 source마다 달라 추출 규칙이 사이트별로 달라질 수 있다.
- OpenAI에 summary를 억지로 맞추려 하면 구현 복잡도만 커지고 품질은 낮을 수 있다.
- 상세 페이지까지 추가 요청이 필요해지면 응답 속도 저하 가능성이 있다.
- 제목/요약 정제 규칙을 과하게 적용하면 오히려 중요한 문구를 지울 수 있다.

## 9. 이번 구현의 한 줄 정의
- 다음 구현은 `기사 보드에 더 많은 기능을 얹는 작업`이 아니라, `지금 있는 공식 아티클을 더 잘 읽고 판단하게 만드는 작업`이다.
