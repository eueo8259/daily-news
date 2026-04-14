package aidailynews.backend.presentation.article.dto;

import aidailynews.backend.domain.article.OfficialArticle;
import java.time.OffsetDateTime;

public record ArticleCardResponse(
        String provider,
        String contentType,
        String title,
        String source,
        String summary,
        String url,
        OffsetDateTime publishedAt,
        boolean liked
) {
    public static ArticleCardResponse from(OfficialArticle article, boolean liked) {
        return new ArticleCardResponse(
                article.provider(),
                article.contentType(),
                article.title(),
                article.source(),
                article.summary(),
                article.url(),
                article.publishedAt(),
                liked
        );
    }
}
