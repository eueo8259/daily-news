package aidailynews.backend.application.article;

import aidailynews.backend.application.article.command.SaveLikedArticleCommand;
import aidailynews.backend.domain.likedarticle.LikedArticle;
import aidailynews.backend.infrastructure.persistence.likedarticle.LikedArticleEntity;
import aidailynews.backend.infrastructure.persistence.likedarticle.LikedArticleJpaRepository;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LikedArticleService {

    private final LikedArticleJpaRepository likedArticleRepository;
    private final Clock clock;

    public LikedArticleService(LikedArticleJpaRepository likedArticleRepository, Clock clock) {
        this.likedArticleRepository = likedArticleRepository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public Set<String> findLikedUrls(Collection<String> urls) {
        if (urls == null || urls.isEmpty()) {
            return Set.of();
        }

        return likedArticleRepository.findByUrlIn(urls).stream()
                .map(LikedArticleEntity::getUrl)
                .collect(Collectors.toSet());
    }

    @Transactional(readOnly = true)
    public List<LikedArticle> listLikedArticles() {
        return likedArticleRepository.findAllByOrderByLikedAtDesc().stream()
                .map(LikedArticleService::toDomain)
                .toList();
    }

    @Transactional
    public LikedArticle saveLike(SaveLikedArticleCommand command) {
        OffsetDateTime likedAt = OffsetDateTime.now(clock);

        LikedArticleEntity likedArticle = likedArticleRepository.findByUrl(command.url())
                .map(existing -> {
                    existing.refreshFrom(
                            command.provider(),
                            command.contentType(),
                            command.title(),
                            command.source(),
                            command.summary(),
                            command.publishedAt(),
                            likedAt
                    );
                    return existing;
                })
                .orElseGet(() -> new LikedArticleEntity(
                        command.provider(),
                        command.contentType(),
                        command.title(),
                        command.source(),
                        command.summary(),
                        command.url(),
                        command.publishedAt(),
                        likedAt
                ));

        return toDomain(likedArticleRepository.save(likedArticle));
    }

    @Transactional
    public void removeLike(String url) {
        if (url == null || url.isBlank()) {
            return;
        }

        likedArticleRepository.deleteByUrl(url.trim());
    }

    private static LikedArticle toDomain(LikedArticleEntity likedArticle) {
        return new LikedArticle(
                likedArticle.getProvider(),
                likedArticle.getContentType(),
                likedArticle.getTitle(),
                likedArticle.getSource(),
                likedArticle.getSummary(),
                likedArticle.getUrl(),
                likedArticle.getPublishedAt(),
                likedArticle.getLikedAt()
        );
    }
}
