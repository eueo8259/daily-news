# Implementation Research

## 1. 현재 백엔드 역할
- 최신 기사 보드 백엔드는 두 가지 흐름으로 나뉜다.
- `GET /api/articles`
  - OpenAI / Anthropic 공식 페이지를 수집해 최근 6개월 기사만 응답한다.
- `GET/POST/DELETE /api/articles/liked`
  - 사용자가 좋아요한 기사만 MySQL에 저장하고 조회/삭제한다.

## 2. 리팩터링 전 구조 문제
- 컨트롤러 안에 request/response DTO가 같이 들어 있었다.
- 서비스 안에 `record` 기반 command/result 타입이 같이 들어 있었다.
- JPA 엔티티와 저장소가 `article` 패키지에 같이 있어 domain과 persistence 경계가 흐렸다.
- 수집기 계층도 `rss` 패키지에 묶여 있었지만 실제로는 공식 HTML 수집 adapter 역할이 더 컸다.

## 3. 이번 리팩터링 목표
- 기능은 그대로 유지한다.
- 패키지 경계를 `presentation / application / domain / infrastructure` 기준으로 다시 나눈다.
- 컨트롤러가 서비스 내부 타입에 직접 의존하지 않게 만든다.
- 좋아요 저장 로직이 persistence 구현체에 덜 끌려 보이도록 정리한다.

## 4. 실제 반영한 구조

### Presentation
- [ArticleController.java](C:/ai-daily-news/backend/ai-daily-news/src/main/java/aidailynews/backend/presentation/article/ArticleController.java)
- DTO
  - [ArticleCardResponse.java](C:/ai-daily-news/backend/ai-daily-news/src/main/java/aidailynews/backend/presentation/article/dto/ArticleCardResponse.java)
  - [LikedArticleResponse.java](C:/ai-daily-news/backend/ai-daily-news/src/main/java/aidailynews/backend/presentation/article/dto/LikedArticleResponse.java)
  - [SaveLikedArticleRequest.java](C:/ai-daily-news/backend/ai-daily-news/src/main/java/aidailynews/backend/presentation/article/dto/SaveLikedArticleRequest.java)

### Application
- [OfficialArticleService.java](C:/ai-daily-news/backend/ai-daily-news/src/main/java/aidailynews/backend/application/article/OfficialArticleService.java)
- [LikedArticleService.java](C:/ai-daily-news/backend/ai-daily-news/src/main/java/aidailynews/backend/application/article/LikedArticleService.java)
- Command
  - [SaveLikedArticleCommand.java](C:/ai-daily-news/backend/ai-daily-news/src/main/java/aidailynews/backend/application/article/command/SaveLikedArticleCommand.java)

### Domain
- [OfficialArticle.java](C:/ai-daily-news/backend/ai-daily-news/src/main/java/aidailynews/backend/domain/article/OfficialArticle.java)
- [LikedArticle.java](C:/ai-daily-news/backend/ai-daily-news/src/main/java/aidailynews/backend/domain/likedarticle/LikedArticle.java)

### Infrastructure
- 수집
- [OfficialSourceCollector.java](C:/ai-daily-news/backend/ai-daily-news/src/main/java/aidailynews/backend/infrastructure/collection/OfficialSourceCollector.java)
- [OfficialHtmlCollector.java](C:/ai-daily-news/backend/ai-daily-news/src/main/java/aidailynews/backend/infrastructure/collection/OfficialHtmlCollector.java)
- [CollectedArticle.java](C:/ai-daily-news/backend/ai-daily-news/src/main/java/aidailynews/backend/infrastructure/collection/CollectedArticle.java)
- 저장
  - [LikedArticleEntity.java](C:/ai-daily-news/backend/ai-daily-news/src/main/java/aidailynews/backend/infrastructure/persistence/likedarticle/LikedArticleEntity.java)
  - [LikedArticleJpaRepository.java](C:/ai-daily-news/backend/ai-daily-news/src/main/java/aidailynews/backend/infrastructure/persistence/likedarticle/LikedArticleJpaRepository.java)

## 5. 판단
- 이번 작업은 완전한 hexagonal architecture까지 밀어붙인 건 아니다.
- 대신 최신 기사 보드 구조에서 가장 거슬리던 부분인
  - controller 내부 DTO
  - service 내부 record
  - persistence 혼재
  - 수집 adapter 위치 모호함
  를 실제 코드 레벨에서 분리했다.
- 현재 규모에서는 이 정도가 가장 읽기 좋고 유지보수하기 좋은 DDD 스타일 정리라고 판단했다.

## 6. 검증 포인트
- API 계약은 그대로 유지되어야 한다.
- 최근 6개월 필터와 날짜 추론은 기존처럼 동작해야 한다.
- 좋아요 저장/조회/삭제가 그대로 동작해야 한다.
- 패키지 이동 후 테스트가 모두 통과해야 한다.
