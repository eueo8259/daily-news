package aidailynews.backend.rss;

import java.time.OffsetDateTime;

public record RssArticle(
        String sourceName,
        String title,
        String url,
        String summary,
        OffsetDateTime publishedAt
) {
}
