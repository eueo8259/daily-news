package aidailynews.backend.domain.article;

import java.time.OffsetDateTime;

public record OfficialArticle(
        String provider,
        String contentType,
        String source,
        String title,
        String url,
        String summary,
        OffsetDateTime publishedAt
) {
}
