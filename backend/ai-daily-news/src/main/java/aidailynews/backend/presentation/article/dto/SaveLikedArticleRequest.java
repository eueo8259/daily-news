package aidailynews.backend.presentation.article.dto;

import aidailynews.backend.application.article.command.SaveLikedArticleCommand;
import java.time.OffsetDateTime;

public record SaveLikedArticleRequest(
        String provider,
        String contentType,
        String title,
        String source,
        String summary,
        String url,
        OffsetDateTime publishedAt
) {
    public SaveLikedArticleCommand toCommand() {
        return new SaveLikedArticleCommand(
                provider,
                contentType,
                title,
                source,
                summary,
                url,
                publishedAt
        );
    }
}
