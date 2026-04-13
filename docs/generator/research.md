# Generator Research

## Goal Of This Research
- Re-describe the current project from the actual `develop` branch codebase.
- Avoid describing an intended future shape as if it already exists.
- Use this document as the source of truth for rewriting `README.md`.

## Current Product Shape
- The project is an AI article reading board focused on:
  - a live collected article list
  - a liked-article list stored in MySQL
- The frontend is no longer a simple single list.
- The user can:
  - browse collected articles
  - filter by provider (`OpenAI`, `Anthropic`)
  - filter by content type (`Research`, `News`)
  - like/unlike articles
  - switch between `All articles` and `Liked articles`

## What The Backend Actually Does

### API surface
- [ArticleController.java](C:/ai-daily-news/backend/ai-daily-news/src/main/java/aidailynews/backend/api/ArticleController.java)
  - `GET /api/articles`
    - returns collected article cards
    - includes `liked` state for each article
  - `GET /api/articles/liked`
    - returns liked articles from MySQL
  - `POST /api/articles/liked`
    - stores liked article metadata
  - `DELETE /api/articles/liked?url=...`
    - removes a liked article

### Collection flow
- [RssCollector.java](C:/ai-daily-news/backend/ai-daily-news/src/main/java/aidailynews/backend/rss/RssCollector.java)
  - loops over configured feeds
  - delegates every source to [OfficialHtmlCollector.java](C:/ai-daily-news/backend/ai-daily-news/src/main/java/aidailynews/backend/rss/OfficialHtmlCollector.java)
- [OfficialHtmlCollector.java](C:/ai-daily-news/backend/ai-daily-news/src/main/java/aidailynews/backend/rss/OfficialHtmlCollector.java)
  - fetches HTML pages through `RestClient`
  - extracts anchor tags and nearby date context
  - only accepts article URLs on:
    - `openai.com`
    - `anthropic.com`
  - classifies supported article paths into:
    - OpenAI Research
    - OpenAI News
    - Anthropic Research
    - Anthropic News

### Effective source boundary
- Even though [application.yml](C:/ai-daily-news/backend/ai-daily-news/src/main/resources/application.yml) still contains older feed entries such as:
  - GitHub Blog
  - Hugging Face Blog
  - Simon Willison
  - Latent Space
- the current collector implementation does **not** actually use them.
- Reason:
  - `OfficialHtmlCollector` explicitly skips unsupported hosts and only processes OpenAI / Anthropic pages.
- Therefore the **effective runtime source boundary** is:
  - OpenAI
  - Anthropic

### Article normalization
- [OfficialArticleService.java](C:/ai-daily-news/backend/ai-daily-news/src/main/java/aidailynews/backend/article/OfficialArticleService.java)
  - deduplicates by URL
  - trims/normalizes title and summary
  - infers `provider`
    - `OpenAI`
    - `Anthropic`
  - infers `contentType`
    - `Research`
    - `News`
  - filters to articles within roughly the last 6 months
  - falls back to date parsing from title text if direct date metadata is missing

## What Is Stored In MySQL
- [LikedArticle.java](C:/ai-daily-news/backend/ai-daily-news/src/main/java/aidailynews/backend/article/LikedArticle.java)
- [LikedArticleRepository.java](C:/ai-daily-news/backend/ai-daily-news/src/main/java/aidailynews/backend/article/LikedArticleRepository.java)
- [LikedArticleService.java](C:/ai-daily-news/backend/ai-daily-news/src/main/java/aidailynews/backend/article/LikedArticleService.java)

Current persistence boundary:
- collected live articles are **not** stored as the primary feed source
- only liked articles are persisted

This means the current service model is:
- live collection on request
- durable liked list in MySQL

## What The Frontend Actually Does
- [App.tsx](C:/ai-daily-news/frontend/src/App.tsx)
  - loads:
    - `/api/articles`
    - `/api/articles/liked`
  - presents two views:
    - `All articles`
    - `Liked articles`
  - exposes filters:
    - provider filter
    - content type filter
  - supports `Like` / `Unlike`
  - highlights the first visible article as a lead card

### UI structure
- hero panel
- top-level tabs for article view vs liked view
- provider/content filters
- featured lead article
- grid of remaining article cards

## Important Reality Check
- The project is **not** currently “all AI articles from many public sources”.
- The project is also **not** currently “a pure day-based saved digest product only”.
- The actual current implementation is:
  - an OpenAI / Anthropic article board
  - using HTML-based collection
  - filtered to roughly the last 6 months
  - with MySQL-backed liked persistence

## Mismatches / Technical Debt

### 1. Config still carries legacy feed entries
- [application.yml](C:/ai-daily-news/backend/ai-daily-news/src/main/resources/application.yml) still lists several older feeds.
- But the effective collector only supports OpenAI / Anthropic hosts.
- So the config and runtime behavior are not fully aligned.

### 2. Legacy digest-oriented configuration remains
- `app.discord.webhook-url`
- `app.digest.cron`
- `app.digest.zone`
- These settings exist in config, but the current main user-facing flow is centered on `/api/articles` and liked articles.

### 3. Title quality is still imperfect
- Some collected titles still include extra metadata or card noise.
- This is a presentation-quality issue, not the main architecture.

## Runtime Model On Current Develop
- MySQL:
  - `docker compose up -d mysql`
- Backend:
  - `cd backend/ai-daily-news`
  - set `DB_PORT=3307` if using the local compose setup
  - `.\gradlew.bat bootRun`
- Frontend:
  - `cd frontend`
  - `npm.cmd run dev`

## README Rewrite Guidance
The README should describe the project as:
- an AI article curation / reading board
- focused on OpenAI and Anthropic content
- with live article collection plus liked persistence

The README should **not** claim:
- that many external educational blogs are actively used in the current runtime
- that the product is strictly “daily only” if the actual feed logic is now 6-month recency based
- that the architecture is cleaner or more finalized than the current code really is
