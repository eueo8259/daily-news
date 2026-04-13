# Generator Plan

## Objective
Extend the current article collector so that it:
1. only returns roughly the last 6 months of articles
2. persists liked articles in MySQL
3. lets the frontend show an `All articles` page and a separate `Liked articles` page

## Implementation Steps
1. Re-introduce minimal JPA/MySQL support only for liked articles.
2. Add `LikedArticle` entity, repository, and service.
3. Filter collected articles by `publishedAt >= now - 6 months`.
   - Use collector date metadata first.
   - Fall back to parsing title dates when metadata is missing.
4. Extend `/api/articles` to include `liked`.
5. Add liked article APIs for list/save/delete.
6. Update the frontend to:
   - toggle like/unlike
   - separate the collected list and liked list into different views
   - keep provider/content filters for the live list
7. Update runtime docs and local run skill for MySQL.
8. Re-run backend test/build and frontend build/e2e checks.

## Acceptance Criteria
- `/api/articles` returns only articles from roughly the last 6 months.
- Each live article includes whether it is already liked.
- Users can like an article and persist it in MySQL.
- Users can unlike an article.
- Users can move between the full collected list and the liked article list without mixing the two views.
- Local runtime docs mention MySQL again.
