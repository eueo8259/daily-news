# Generator Research

## Current Product Goal
- Collect official OpenAI and Anthropic documents.
- Return the collected list directly from the backend.
- Show the full list in the frontend without database storage, filtering, or selection.

## Why The Previous Structure Was Wrong
- The previous flow stored articles in MySQL and mixed in older accumulated data.
- It also added AI filtering, top-pick selection, saved state, and Discord delivery.
- Those layers were outside the current requirement and made debugging harder.

## Current Backend Shape
- [ArticleController.java](C:/ai-daily-news/backend/ai-daily-news/src/main/java/aidailynews/backend/api/ArticleController.java)
  - exposes `GET /api/articles`
- [OfficialArticleService.java](C:/ai-daily-news/backend/ai-daily-news/src/main/java/aidailynews/backend/article/OfficialArticleService.java)
  - collects, normalizes, deduplicates, and sorts official documents
- [RssCollector.java](C:/ai-daily-news/backend/ai-daily-news/src/main/java/aidailynews/backend/rss/RssCollector.java)
  - dispatches official source collection
- [OfficialHtmlCollector.java](C:/ai-daily-news/backend/ai-daily-news/src/main/java/aidailynews/backend/rss/OfficialHtmlCollector.java)
  - parses OpenAI and Anthropic HTML pages

## Removed Layers
- JPA entity/repository storage
- digest run API
- scheduler
- AI keyword/LLM filtering
- top-3 selection
- Discord notifier
- saved article state

## Current Frontend Shape
- [App.tsx](C:/ai-daily-news/frontend/src/App.tsx)
  - loads `/api/articles`
  - renders a single official document list

## Runtime Model
- Backend only needs `.\gradlew.bat bootRun`
- Frontend only needs `npm.cmd run dev`
- No Docker or MySQL is required for the current flow
