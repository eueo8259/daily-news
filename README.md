# AI Daily News

AI 관련 아티클을 수집하고, 하루치 읽을거리를 정리해 보여주는 데일리 리딩 보드 프로젝트입니다.  
백엔드는 RSS/HTML 소스를 수집해 전날 게시된 글을 선별하고, 프런트는 읽기 흐름과 저장 목록을 분리해 보여줍니다.

## Service Preview

![AI Daily News UI](docs/assets/service-ui.png)

- 메인 보드에서 오늘 읽을 아티클을 확인
- 리드 아티클과 나머지 리스트를 분리해서 가독성 확보
- 마음에 드는 글은 `Save`로 별도 목록에 보관

## What It Does

### 1. 아티클 수집
- 공식/교육용 RSS와 HTML 소스를 수집합니다.
- 현재 구성에는 OpenAI, Anthropic, Hugging Face, GitHub Blog, Simon Willison, Latent Space 등이 포함됩니다.

### 2. 하루치 digest 생성
- 수집된 글 중 `전날 게시된 글`만 남깁니다.
- 키워드 필터와 LLM 필터를 거쳐 개발자에게 유용한 글만 통과시킵니다.
- 최종적으로 상위 3개를 선별해 digest 대상으로 마킹합니다.

### 3. 읽기 보드 제공
- 프런트는 `/api/articles`로 오늘 읽을 목록을 가져옵니다.
- `Lead story`와 나머지 카드형 목록을 나눠 보여줍니다.
- 저장한 글은 `/api/articles/saved`를 통해 별도 패널에서 다시 볼 수 있습니다.

### 4. 저장 흐름
- 각 아티클은 `Save` / `Saved` 토글을 가집니다.
- 저장 상태는 MySQL에 유지되며 새로고침 후에도 남습니다.

## Tech Stack

- Backend: Spring Boot, Spring Data JPA, MySQL
- Frontend: React, Vite, TypeScript
- Automation: Playwright
- Infra(Local): Docker Compose

## Project Structure

```text
backend/ai-daily-news/
  src/main/java/aidailynews/backend/
    api/            # article, digest API
    article/        # entity, repository, filter, selection
    digest/         # daily digest orchestration
    discord/        # discord notifier
    rss/            # RSS/HTML collector
    scheduler/      # scheduled digest trigger

frontend/
  src/
    App.tsx         # reading board UI
    styles.css      # main styling
  tests/e2e/        # Playwright tests

docs/
  assets/           # README image assets
```

## Core Flow

```mermaid
flowchart LR
  A["RSS / HTML Sources"] --> B["RssCollector"]
  B --> C["DailyDigestService"]
  C --> D["Keyword / LLM Filter"]
  D --> E["ArticleSelectionService"]
  E --> F["MySQL"]
  F --> G["/api/articles"]
  F --> H["/api/articles/saved"]
  G --> I["React Reading Board"]
  H --> I
```

## API Overview

### Digest
- `POST /api/digest/run`
  - 수집 → 필터링 → 선별 → Discord 전송까지 한 번에 실행

### Articles
- `GET /api/articles`
  - 전날 게시된 읽을거리 목록 반환
- `GET /api/articles/saved`
  - 저장된 아티클 목록 반환
- `POST /api/articles/{articleId}/save`
  - 아티클 저장
- `DELETE /api/articles/{articleId}/save`
  - 아티클 저장 해제

## Local Run

### 1. MySQL 실행

```powershell
docker compose up -d mysql
```

기본 로컬 설정
- host: `localhost`
- port: `3307`
- database: `ai_daily_news`
- username: `root`
- password: `root`

### 2. Backend 실행

```powershell
cd backend/ai-daily-news
.\gradlew.bat bootRun
```

### 3. Frontend 실행

```powershell
cd frontend
npm.cmd run dev
```

### 4. 브라우저 접속

- Frontend: [http://127.0.0.1:5173](http://127.0.0.1:5173)
- Backend API: [http://127.0.0.1:8080/api/articles](http://127.0.0.1:8080/api/articles)

## Verification

### Backend

```powershell
cd backend/ai-daily-news
.\gradlew.bat test build
```

### Frontend build

```powershell
cd frontend
npm.cmd run build
```

### E2E

```powershell
cd frontend
npm.cmd run test:e2e
```

### Real backend smoke

```powershell
cd frontend
npm.cmd run test:e2e:real
```

## Current Notes

- 현재 `develop` 기준 UI는 읽기 흐름과 저장 흐름을 중심으로 정리되어 있습니다.
- 수집 결과가 없는 날에는 empty state가 보일 수 있습니다.
- Discord webhook은 placeholder 값으로 남아 있으므로 실제 사용 전 별도 설정이 필요합니다.

## Future Directions

- 수집 소스 품질 개선
- 필터/선별 기준 고도화
- 저장 목록 UX 보강
- 추천/태그 체계 정교화
