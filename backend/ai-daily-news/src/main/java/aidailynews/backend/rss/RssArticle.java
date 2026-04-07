package aidailynews.backend.rss;

import java.time.OffsetDateTime;

public record RssArticle(
        String title,
        String url,
        String summary,
        OffsetDateTime publishedAt
) {
}
