# Generator Execution

## Summary
- Kept the live official article collector.
- Added a 6-month recency boundary for the live feed.
- Added MySQL-backed liked-article persistence.
- Split the frontend into `All articles` and `Liked articles` views.

## Code Changes
- Backend:
  - [OfficialArticleService.java](C:/ai-daily-news/backend/ai-daily-news/src/main/java/aidailynews/backend/article/OfficialArticleService.java)
    - filters the live feed to roughly the last 6 months
    - falls back to parsing English/Korean dates from article titles when needed
  - [ArticleController.java](C:/ai-daily-news/backend/ai-daily-news/src/main/java/aidailynews/backend/api/ArticleController.java)
    - returns `liked` state on live articles
    - exposes liked list/save/delete APIs
  - [LikedArticle.java](C:/ai-daily-news/backend/ai-daily-news/src/main/java/aidailynews/backend/article/LikedArticle.java)
  - [LikedArticleRepository.java](C:/ai-daily-news/backend/ai-daily-news/src/main/java/aidailynews/backend/article/LikedArticleRepository.java)
  - [LikedArticleService.java](C:/ai-daily-news/backend/ai-daily-news/src/main/java/aidailynews/backend/article/LikedArticleService.java)
  - [application.yml](C:/ai-daily-news/backend/ai-daily-news/src/main/resources/application.yml)
    - MySQL datasource restored for liked persistence without tracked credentials
  - [docker-compose.yml](C:/ai-daily-news/docker-compose.yml)
    - local MySQL runtime added back with `.env`-driven credentials
- Frontend:
  - [App.tsx](C:/ai-daily-news/frontend/src/App.tsx)
    - separates `All articles` and `Liked articles`
    - supports like/unlike
  - [styles.css](C:/ai-daily-news/frontend/src/styles.css)
    - adds page-tab and like-button styles

## Verification
- Backend:
  - `.\gradlew.bat test build`
  - status: pass
- Frontend:
  - `npm.cmd run build`
  - status: pass
  - `npm.cmd run test:e2e`
  - status: pass
  - `npm.cmd run test:e2e:real`
  - status: pass

## Runtime Evidence
- MySQL:
  - `docker compose up -d mysql`
  - confirmed healthy in local runtime
  - `docker compose ps` shows `ai-daily-news-mysql` healthy on `3307`
- Local secrets:
  - runtime now expects `.env` copied from `.env.example`
  - tracked files no longer carry concrete MySQL usernames or passwords
- Backend runtime:
  - `GET http://127.0.0.1:8080/api/articles`
  - confirmed non-empty JSON response after the date-parsing fix
  - current rerun returned `40` live articles
- Frontend runtime:
  - `http://127.0.0.1:5173`
  - confirmed responding with `200`
- Real smoke:
  - `npm.cmd run test:e2e:real`
  - passed after the smoke script prepared Docker/MySQL and backend runtime before launching Playwright

## Current Limitation
- Title extraction is still imperfect for some research/news cards.
- Some titles still include extra source-card metadata.
- This is a content-quality issue, not a blocking runtime/verification issue.
