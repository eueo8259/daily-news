package aidailynews.backend.infrastructure.persistence.likedarticle;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;

@Entity
@Table(name = "liked_articles")
public class LikedArticleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 40)
    private String provider;

    @Column(nullable = false, length = 40)
    private String contentType;

    @Column(nullable = false, length = 300)
    private String title;

    @Column(nullable = false, length = 120)
    private String source;

    @Column(nullable = false, length = 3900)
    private String summary;

    @Column(nullable = false, unique = true, length = 1000)
    private String url;

    @Column
    private OffsetDateTime publishedAt;

    @Column(nullable = false)
    private OffsetDateTime likedAt;

    protected LikedArticleEntity() {
    }

    public LikedArticleEntity(
            String provider,
            String contentType,
            String title,
            String source,
            String summary,
            String url,
            OffsetDateTime publishedAt,
            OffsetDateTime likedAt
    ) {
        this.provider = provider;
        this.contentType = contentType;
        this.title = title;
        this.source = source;
        this.summary = summary;
        this.url = url;
        this.publishedAt = publishedAt;
        this.likedAt = likedAt;
    }

    public void refreshFrom(
            String provider,
            String contentType,
            String title,
            String source,
            String summary,
            OffsetDateTime publishedAt,
            OffsetDateTime likedAt
    ) {
        this.provider = provider;
        this.contentType = contentType;
        this.title = title;
        this.source = source;
        this.summary = summary;
        this.publishedAt = publishedAt;
        this.likedAt = likedAt;
    }

    public Long getId() {
        return id;
    }

    public String getProvider() {
        return provider;
    }

    public String getContentType() {
        return contentType;
    }

    public String getTitle() {
        return title;
    }

    public String getSource() {
        return source;
    }

    public String getSummary() {
        return summary;
    }

    public String getUrl() {
        return url;
    }

    public OffsetDateTime getPublishedAt() {
        return publishedAt;
    }

    public OffsetDateTime getLikedAt() {
        return likedAt;
    }
}
