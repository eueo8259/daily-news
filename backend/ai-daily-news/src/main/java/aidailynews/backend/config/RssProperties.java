package aidailynews.backend.config;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.rss")
public record RssProperties(
        List<FeedSource> feeds
) {
    public record FeedSource(
            String name,
            String url
    ) {}
}
