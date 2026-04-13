# Generator Research

## Current Product Goal
- Collect official OpenAI and Anthropic articles.
- Return only articles from roughly the last 6 months.
- Persist liked articles in MySQL.
- Show the live article list and the liked article list in the frontend.

## Why This Shape Fits Better
- The main feed stays live and avoids mixing old accumulated DB data into the reading list.
- Persistence is limited to actual user intent: liked articles.
- The 6-month boundary keeps the feed closer to current material without needing deep archive crawling.
- The UI is now split into two user-facing views:
  - `All articles`
  - `Liked articles`
  so the collected feed and the saved list are no longer mixed into one section.

## Current Backend Shape
- [ArticleController.java](C:/ai-daily-news/backend/ai-daily-news/src/main/java/aidailynews/backend/api/ArticleController.java)
  - exposes `GET /api/articles`
  - exposes `GET /api/articles/liked`
  - exposes `POST /api/articles/liked`
  - exposes `DELETE /api/articles/liked`
- [OfficialArticleService.java](C:/ai-daily-news/backend/ai-daily-news/src/main/java/aidailynews/backend/article/OfficialArticleService.java)
  - collects, normalizes, deduplicates, filters to the last 6 months, and sorts official articles
  - uses `publishedAt` from the collector first, then falls back to parsing English/Korean dates from article titles when needed
- [LikedArticleService.java](C:/ai-daily-news/backend/ai-daily-news/src/main/java/aidailynews/backend/article/LikedArticleService.java)
  - persists liked article metadata to MySQL
- [LikedArticle.java](C:/ai-daily-news/backend/ai-daily-news/src/main/java/aidailynews/backend/article/LikedArticle.java)
  - stores liked article rows
- [RssCollector.java](C:/ai-daily-news/backend/ai-daily-news/src/main/java/aidailynews/backend/rss/RssCollector.java)
  - dispatches official source collection
- [OfficialHtmlCollector.java](C:/ai-daily-news/backend/ai-daily-news/src/main/java/aidailynews/backend/rss/OfficialHtmlCollector.java)
  - parses OpenAI and Anthropic HTML pages
  - currently focuses on research/news article links rather than general docs/guides pages

## Persistence Boundary
- Collected articles are not stored in MySQL.
- Only liked articles are stored in MySQL.
- This keeps the collector stateless while still giving users a durable saved list.

## Date Boundary
- The feed keeps only articles whose resolved `publishedAt` is within roughly the last 6 months.
- `publishedAt` can come from:
  - HTML date metadata near the article link
  - English date text inside the article title
  - Korean date text inside the article title
- If no usable date can be resolved, the article is currently excluded from the live list.

## Current Frontend Shape
- [App.tsx](C:/ai-daily-news/frontend/src/App.tsx)
  - loads `/api/articles` and `/api/articles/liked`
  - renders an `All articles` view
  - renders a separate `Liked articles` view
  - supports like/unlike
  - keeps provider/content filters on the live article view

## Known Current Limitation
- Title extraction is still imperfect for some research/news cards.
- Some titles include extra category or date text from the source card.
- This does not block the main flow, but it is still a quality issue worth a later cleanup pass.

## Runtime Model
- MySQL: `docker compose up -d mysql`
- Local secrets: `.env` copied from `.env.example`
- Backend: `.\gradlew.bat bootRun` after loading `.env`
- Frontend: `npm.cmd run dev`
