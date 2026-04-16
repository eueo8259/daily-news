# Research

## 1. 요청 해석
- 플래너가 작성한 [research.md](C:/ai-daily-news/docs/planner/research.md), [plan.md](C:/ai-daily-news/docs/planner/plan.md)를 현재 코드와 대조해 generator 관점의 구현 정리 문서를 작성한다.
- 이번 단계의 목적은 구현이 아니라, `지금 무엇을 어떻게 구현해야 하는가`를 현재 기사 보드 구조 기준으로 다시 정의하는 것이다.
- 수정 범위는 [docs/generator/research.md](C:/ai-daily-news/docs/generator/research.md), [docs/generator/plan.md](C:/ai-daily-news/docs/generator/plan.md)로 한정한다.

## 2. 현재 코드 구조 요약

### 2.1 백엔드
- [ArticleController.java](C:/ai-daily-news/backend/ai-daily-news/src/main/java/aidailynews/backend/presentation/article/ArticleController.java)
  - `GET /api/articles`
  - `GET /api/articles/liked`
  - `POST /api/articles/liked`
  - `DELETE /api/articles/liked`
- [OfficialArticleService.java](C:/ai-daily-news/backend/ai-daily-news/src/main/java/aidailynews/backend/application/article/OfficialArticleService.java)
  - 공식 HTML 수집 결과를 정규화한다.
  - 최근 6개월 필터를 적용한다.
  - provider, contentType, source, title, summary, publishedAt를 가공한다.
- [OfficialSourceCollector.java](C:/ai-daily-news/backend/ai-daily-news/src/main/java/aidailynews/backend/infrastructure/collection/OfficialSourceCollector.java)
  - OpenAI / Anthropic 공식 소스 목록을 순회한다.
- [OfficialHtmlCollector.java](C:/ai-daily-news/backend/ai-daily-news/src/main/java/aidailynews/backend/infrastructure/collection/OfficialHtmlCollector.java)
  - 공식 HTML 페이지에서 article 링크와 메타데이터를 추출한다.
- [LikedArticleService.java](C:/ai-daily-news/backend/ai-daily-news/src/main/java/aidailynews/backend/application/article/LikedArticleService.java)
  - 좋아요한 아티클만 MySQL에 저장하고 조회한다.
- [LikedArticleEntity.java](C:/ai-daily-news/backend/ai-daily-news/src/main/java/aidailynews/backend/infrastructure/persistence/likedarticle/LikedArticleEntity.java)
  - 좋아요 persistence entity다.

### 2.2 프런트엔드
- [App.tsx](C:/ai-daily-news/frontend/src/App.tsx)
  - `All articles / Liked articles` 탭 구조다.
  - `OpenAI / Anthropic`, `Research / News` 필터를 제공한다.
  - 대표 기사 1건 + 나머지 카드 목록 구조다.
- 현재 UI는 기사 목록 탐색과 좋아요 저장은 가능하지만, `왜 지금 읽을 만한지`를 강하게 설명하는 단계까지는 아니다.

### 2.3 설정
- [application.yml](C:/ai-daily-news/backend/ai-daily-news/src/main/resources/application.yml)
  - OpenAI Research
  - OpenAI News
  - Anthropic Research
  - Anthropic News
- 전체 기사 목록은 DB에 저장하지 않고 live fetch 결과를 반환한다.
- MySQL은 좋아요한 아티클만 저장한다.

## 3. 플래너 문서와 현재 코드의 접점
- 플래너 문서는 현재 서비스를 `공식 AI 아티클 보드`에서 `학습용 리딩 보드`로 강화하는 방향으로 보고 있다.
- 플래너가 다음 우선순위로 잡은 것은 `더 많은 source 추가`보다 `읽기 판단 보강`이다.
- 특히 Sprint 1의 핵심은 사용자가 카드만 보고도 `읽을 가치가 있는지 빠르게 판단`할 수 있게 만드는 것이다.

현재 코드는 이 목표를 위한 기반은 이미 갖고 있다.
- 공식 소스만 수집한다.
- Research / News 분류가 있다.
- OpenAI / Anthropic 분류가 있다.
- 좋아요 저장이 있다.

다만 아래 지점은 아직 비어 있다.
- 카드에서 판단 재료가 제목 외에는 약하다.
- summary 품질이 source마다 크게 다르다.
- 왜 대표 기사인지, 왜 읽을 만한지 설명하는 레이어가 없다.
- 좋아요 목록은 저장소 역할은 하지만 학습 흐름 역할은 약하다.

## 4. 현재 구현의 강점
- 공식 소스만 다루므로 신뢰도가 높다.
- `전체 목록 live fetch / 좋아요만 DB 저장` 구조가 단순하고 목적에 맞다.
- `All articles / Liked articles` 분리가 이미 되어 있어 학습 흐름으로 확장하기 좋다.
- 백엔드는 이미 `presentation / application / domain / infrastructure`로 나뉘어 있어 다음 구현 위치가 비교적 명확하다.

## 5. 현재 구현의 한계

### 5.1 읽기 판단 재료 부족
- 현재 카드에서 가장 강한 정보는 제목, 출처, 날짜다.
- summary가 비어 있거나 품질이 낮으면 사용자는 여전히 제목만 보고 판단해야 한다.
- 플래너가 강조한 `읽기 가치 판단 보강` 목표와 직접 맞닿는 갭이다.

### 5.2 대표 기사 선정 이유 부재
- 대표 기사 레이아웃은 존재하지만, 왜 대표로 보이는지 설명되지 않는다.
- 결과적으로 UI는 정리되어 있어도 제품 판단 로직은 약하게 느껴진다.

### 5.3 좋아요 목록의 학습 흐름 약함
- 좋아요 저장/조회는 이미 구현되어 있다.
- 다만 좋아요한 뒤 다시 돌아왔을 때 어떤 글부터 다시 봐야 하는지, 어떤 상태인지 같은 학습 보드 경험은 아직 부족하다.

### 5.4 수집 품질 편차
- 현재 수집은 공식 HTML 목록 페이지에서 메타데이터를 추출한다.
- 즉 기사 상세 페이지를 다시 읽어 풍부한 summary를 만드는 구조는 아니다.

### 5.5 source별 summary 가능성 차이
- 실제 공식 사이트를 확인해보면 source마다 가져올 수 있는 정보 수준이 다르다.
- Anthropic Research / Anthropic News는 목록 페이지 단계에서 제목 옆 또는 아래에 설명문 성격의 텍스트가 붙어 있다.
- 반면 OpenAI Research / OpenAI News는 목록 페이지에서 제목, 날짜, 카테고리 중심 구조가 강하고, 공통 규칙으로 뽑을 수 있는 summary가 약하다.
- 즉 `summary 보강`은 전 source 공통 규칙으로 처리하기보다 source별 전략으로 다루는 것이 맞다.

## 6. generator 관점의 다음 구현 방향
- 플래너 문서 기준 다음 구현은 `Sprint 1: 읽을 가치 판단 보강`으로 해석하는 것이 가장 자연스럽다.
- 현재 코드 구조를 보면 이 작업은 완전히 새 기능을 여는 것이 아니라, 이미 있는 기사 보드에 `판단 재료`를 채워 넣는 작업이다.

현실적인 구현 방향은 다음과 같다.
- Anthropic source:
  - 목록 페이지의 summary / excerpt를 적극 활용한다.
- OpenAI source:
  - summary를 무리하게 강제하지 않는다.
  - 제목, 날짜, source, contentType 위계를 더 잘 보이게 한다.
- 공통:
  - fallback 규칙을 정리한다.
  - meaningless placeholder 문구를 줄인다.
  - 카드 UI에서 판단 정보를 더 잘 읽히게 정리한다.

## 7. 이번 단계에서 구현 대상으로 보기 좋은 것
- Anthropic HTML 목록에서 summary / excerpt를 더 안정적으로 가져오기
- OpenAI는 summary 생성 대신 메타 정보 위계를 더 명확하게 정리하기
- source별 fallback 규칙 정리
- 대표 기사에 읽기 판단용 설명을 더 분명하게 노출
- 일반 카드에도 제목 외 판단 정보가 보이도록 조정하기

## 8. 이번 단계에서 구현 대상으로 보기 어려운 것
- 수집 source 대폭 확장
- 추천 알고리즘 고도화
- 사용자별 개인화 추천
- 메모, 진도, 학습 통계 같은 대형 기능
- 전체 기사 저장형 구조로의 변경

## 9. 결론
- 현재 코드는 이미 `공식 아티클 수집 + 필터 + 좋아요 저장`까지 구현된 상태다.
- 플래너 문서가 요구하는 다음 단계는 이 기반 위에 `읽기 판단 보강`을 얹는 것이다.
- 다만 summary 전략은 source별 차이를 인정해야 한다.
- 따라서 generator의 다음 구현 목표는 `Anthropic summary 활용 + OpenAI 메타 강화`를 중심으로 기사 보드의 판단력을 높이는 방향으로 잡는 것이 적절하다.
