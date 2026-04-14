package aidailynews.backend.domain.likedarticle;

import java.time.OffsetDateTime;

public record LikedArticle(
        String provider,
        String contentType,
        String title,
        String source,
        String summary,
        String url,
        OffsetDateTime publishedAt,
        OffsetDateTime likedAt
) {
}
