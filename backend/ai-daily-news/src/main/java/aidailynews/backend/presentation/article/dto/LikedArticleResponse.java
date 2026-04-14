package aidailynews.backend.presentation.article.dto;

import aidailynews.backend.domain.likedarticle.LikedArticle;
import java.time.OffsetDateTime;

public record LikedArticleResponse(
        String provider,
        String contentType,
        String title,
        String source,
        String summary,
        String url,
        OffsetDateTime publishedAt,
        OffsetDateTime likedAt
) {
    public static LikedArticleResponse from(LikedArticle article) {
        return new LikedArticleResponse(
                article.provider(),
                article.contentType(),
                article.title(),
                article.source(),
                article.summary(),
                article.url(),
                article.publishedAt(),
                article.likedAt()
        );
    }
}
