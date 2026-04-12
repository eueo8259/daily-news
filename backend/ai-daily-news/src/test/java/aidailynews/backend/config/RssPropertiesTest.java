package aidailynews.backend.config;

import static org.assertj.core.api.Assertions.assertThat;

import aidailynews.backend.config.RssProperties.FeedSource;
import aidailynews.backend.config.RssProperties.FeedTier;
import aidailynews.backend.config.RssProperties.FeedType;
import java.util.List;
import org.junit.jupiter.api.Test;

class RssPropertiesTest {

    @Test
    void rssSourceCanBeRecognizedFromStructuredConfiguration() {
        FeedSource source = new FeedSource(
                "OpenAI News",
                "https://openai.com/news/rss.xml",
                FeedType.RSS,
                FeedTier.OFFICIAL
        );

        RssProperties properties = new RssProperties(List.of(source));

        assertThat(properties.feeds()).hasSize(1);
        assertThat(properties.feeds().get(0).isRss()).isTrue();
        assertThat(properties.feeds().get(0).tier()).isEqualTo(FeedTier.OFFICIAL);
    }
}
