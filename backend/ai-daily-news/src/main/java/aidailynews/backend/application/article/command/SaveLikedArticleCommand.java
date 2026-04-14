package aidailynews.backend.application.article.command;

import java.time.OffsetDateTime;

public record SaveLikedArticleCommand(
        String provider,
        String contentType,
        String title,
        String source,
        String summary,
        String url,
        OffsetDateTime publishedAt
) {
}
