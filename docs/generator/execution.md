# Generator Execution

## Summary
- Refactored the product to a direct official-document collection flow.
- Removed database-backed article storage and the older digest pipeline.

## Code Changes
- Added:
  - [OfficialArticleService.java](C:/ai-daily-news/backend/ai-daily-news/src/main/java/aidailynews/backend/article/OfficialArticleService.java)
- Simplified:
  - [ArticleController.java](C:/ai-daily-news/backend/ai-daily-news/src/main/java/aidailynews/backend/api/ArticleController.java)
  - [RssCollector.java](C:/ai-daily-news/backend/ai-daily-news/src/main/java/aidailynews/backend/rss/RssCollector.java)
  - [application.yml](C:/ai-daily-news/backend/ai-daily-news/src/main/resources/application.yml)
  - [App.tsx](C:/ai-daily-news/frontend/src/App.tsx)
  - [styles.css](C:/ai-daily-news/frontend/src/styles.css)
- Removed:
  - JPA article storage
  - digest controller/service/result
  - scheduler
  - keyword/LLM filtering
  - selection service
  - Discord notifier

## Verification
- Backend:
  - `.\gradlew.bat test build`
- Frontend:
  - `npm.cmd run build`
  - `npm.cmd run test:e2e`

## Runtime Note
- The current local runtime path is:
  1. start backend
  2. start frontend
  3. call `GET /api/articles`
- MySQL and Docker are no longer part of the required path.
