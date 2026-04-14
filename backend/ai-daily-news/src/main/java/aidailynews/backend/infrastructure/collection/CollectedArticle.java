package aidailynews.backend.infrastructure.collection;

import java.time.OffsetDateTime;

public record CollectedArticle(
        String sourceName,
        String title,
        String url,
        String summary,
        OffsetDateTime publishedAt
) {
}
