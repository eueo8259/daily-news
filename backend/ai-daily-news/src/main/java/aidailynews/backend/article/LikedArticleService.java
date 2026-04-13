package aidailynews.backend.article;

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

    private final LikedArticleRepository likedArticleRepository;
    private final Clock clock;

    public LikedArticleService(LikedArticleRepository likedArticleRepository, Clock clock) {
        this.likedArticleRepository = likedArticleRepository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public Set<String> findLikedUrls(Collection<String> urls) {
        if (urls == null || urls.isEmpty()) {
            return Set.of();
        }

        return likedArticleRepository.findByUrlIn(urls).stream()
                .map(LikedArticle::getUrl)
                .collect(Collectors.toSet());
    }

    @Transactional(readOnly = true)
    public List<LikedArticleSnapshot> listLikedArticles() {
        return likedArticleRepository.findAllByOrderByLikedAtDesc().stream()
                .map(LikedArticleSnapshot::from)
                .toList();
    }

    @Transactional
    public LikedArticleSnapshot saveLike(SaveLikedArticleCommand command) {
        OffsetDateTime likedAt = OffsetDateTime.now(clock);

        LikedArticle likedArticle = likedArticleRepository.findByUrl(command.url())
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
                .orElseGet(() -> new LikedArticle(
                        command.provider(),
                        command.contentType(),
                        command.title(),
                        command.source(),
                        command.summary(),
                        command.url(),
                        command.publishedAt(),
                        likedAt
                ));

        return LikedArticleSnapshot.from(likedArticleRepository.save(likedArticle));
    }

    @Transactional
    public void removeLike(String url) {
        if (url == null || url.isBlank()) {
            return;
        }

        likedArticleRepository.deleteByUrl(url.trim());
    }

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

    public record LikedArticleSnapshot(
            String provider,
            String contentType,
            String title,
            String source,
            String summary,
            String url,
            OffsetDateTime publishedAt,
            OffsetDateTime likedAt
    ) {
        static LikedArticleSnapshot from(LikedArticle likedArticle) {
            return new LikedArticleSnapshot(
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
}
