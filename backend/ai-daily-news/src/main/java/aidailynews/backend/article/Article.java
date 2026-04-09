package aidailynews.backend.article;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;

@Entity
@Table(name = "articles")
public class Article {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, unique = true, length = 1000)
    private String url;

    @Column(length = 4000)
    private String summary;

    private OffsetDateTime publishedAt;

    @Column(nullable = false)
    private OffsetDateTime collectedAt;

    @Column(nullable = false)
    private boolean isAiRelated;

    @Column(nullable = false)
    private boolean isSelected;

    @Column(nullable = false)
    private boolean isSaved;

    protected Article() {
    }

    public Article(
            String title,
            String url,
            String summary,
            OffsetDateTime publishedAt,
            OffsetDateTime collectedAt
    ) {
        this.title = title;
        this.url = url;
        this.summary = summary;
        this.publishedAt = publishedAt;
        this.collectedAt = collectedAt;
        this.isAiRelated = false;
        this.isSelected = false;
        this.isSaved = false;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getUrl() {
        return url;
    }

    public String getSummary() {
        return summary;
    }

    public OffsetDateTime getPublishedAt() {
        return publishedAt;
    }

    public OffsetDateTime getCollectedAt() {
        return collectedAt;
    }

    public boolean isAiRelated() {
        return isAiRelated;
    }

    public boolean isSelected() {
        return isSelected;
    }

    public boolean isSaved() {
        return isSaved;
    }

    public void markAiRelated(boolean aiRelated) {
        this.isAiRelated = aiRelated;
    }

    public void markSelected(boolean selected) {
        this.isSelected = selected;
    }

    public void markSaved(boolean saved) {
        this.isSaved = saved;
    }
}
