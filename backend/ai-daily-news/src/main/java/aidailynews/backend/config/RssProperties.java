package aidailynews.backend.config;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.rss")
public record RssProperties(
        List<FeedSource> feeds
) {
    public enum FeedType {
        RSS,
        HTML
    }

    public enum FeedTier {
        OFFICIAL,
        EDUCATIONAL,
        NEWS
    }

    public record FeedSource(
            String name,
            String url,
            FeedType type,
            FeedTier tier
    ) {
        public boolean isRss() {
            return type == FeedType.RSS;
        }
    }
}
