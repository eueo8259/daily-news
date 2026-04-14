# AI Daily News

OpenAI와 Anthropic의 공식 아티클을 모아 보고, 마음에 드는 글은 좋아요로 저장해 다시 확인할 수 있게 만든 AI 아티클 보드 프로젝트입니다.

현재 서비스 구조는:
- 공식 아티클 라이브 수집
- 최근 6개월 범위 기준 정리
- `All articles / Liked articles` 분리 UI
- 좋아요 저장

## 프로젝트 소개

이 프로젝트는 단순 뉴스 목록이 아니라, 공식 AI 아티클을 빠르게 읽고 다시 볼 글만 남기는 흐름에 초점을 둔 읽기 보드입니다.

사용자는 다음을 할 수 있습니다.
- OpenAI / Anthropic 공식 아티클 목록 확인
- `Research / News` 기준 필터링
- 관심 있는 글에 좋아요 추가/취소
- `Liked articles` 화면에서 저장한 글만 다시 확인

## 핵심 기능

### 1. 공식 아티클 수집
- 백엔드는 OpenAI / Anthropic 공식 페이지를 HTML 기반으로 수집합니다.
- 현재 런타임에서 실질적으로 사용하는 출처는 다음 두 축입니다.
  - OpenAI
  - Anthropic

### 2. 최근 아티클 보드
- 수집된 아티클은 최근 6개월 범위를 기준으로 정리됩니다.
- 프런트에서는 첫 번째 아티클을 대표 카드로 보여주고, 나머지는 카드 그리드로 배치합니다.

### 3. 좋아요 저장
- 사용자가 좋아요를 누른 아티클은 MySQL에 저장됩니다.
- 저장된 아티클은 `Liked articles` 탭에서 다시 확인할 수 있습니다.

### 4. 필터링 UI
- 제공처 필터:
  - `All`
  - `OpenAI`
  - `Anthropic`
- 콘텐츠 필터:
  - `All`
  - `Research`
  - `News`

## 현재 아키텍처

```mermaid
flowchart LR
  A["OpenAI / Anthropic official pages"] --> B["OfficialHtmlCollector"]
  B --> C["OfficialSourceCollector"]
  C --> D["OfficialArticleService"]
  D --> E["GET /api/articles"]
  F["MySQL liked_articles"] --> G["GET/POST/DELETE /api/articles/liked"]
  E --> H["React Reading Board"]
  G --> H
```

핵심 포인트:
- 아티클 목록은 라이브 수집 결과를 기반으로 반환됩니다.
- MySQL에는 전체 아티클 피드가 아니라, 좋아요한 아티클만 저장됩니다.

## 기술 스택

- Backend: Java 21, Spring Boot, Spring Data JPA
- Frontend: React, TypeScript, Vite
- Database: MySQL
- UI Test: Playwright
- Local Infra: Docker Compose
