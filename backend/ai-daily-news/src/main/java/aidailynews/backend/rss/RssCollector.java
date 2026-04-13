package aidailynews.backend.rss;

import aidailynews.backend.config.RssProperties;
import aidailynews.backend.config.RssProperties.FeedSource;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class RssCollector {

    private final RssProperties rssProperties;
    private final OfficialHtmlCollector officialHtmlCollector;

    public RssCollector(RssProperties rssProperties, OfficialHtmlCollector officialHtmlCollector) {
        this.rssProperties = rssProperties;
        this.officialHtmlCollector = officialHtmlCollector;
    }

    public List<RssArticle> collect() {
        List<RssArticle> collectedArticles = new ArrayList<>();
        if (rssProperties.feeds() == null || rssProperties.feeds().isEmpty()) {
            return collectedArticles;
        }

        for (FeedSource feedSource : rssProperties.feeds()) {
            if (feedSource == null || feedSource.url() == null || feedSource.url().isBlank()) {
                continue;
            }
            collectedArticles.addAll(officialHtmlCollector.collect(feedSource));
        }

        return collectedArticles;
    }
}
