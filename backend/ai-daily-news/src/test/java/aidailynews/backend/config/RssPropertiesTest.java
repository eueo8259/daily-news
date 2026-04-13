package aidailynews.backend.config;

import static org.assertj.core.api.Assertions.assertThat;

import aidailynews.backend.config.RssProperties.FeedSource;
import java.util.List;
import org.junit.jupiter.api.Test;

class RssPropertiesTest {

    @Test
    void keepsStructuredOfficialSourceConfiguration() {
        FeedSource source = new FeedSource(
                "OpenAI API Changelog",
                "https://developers.openai.com/api/docs/changelog"
        );

        RssProperties properties = new RssProperties(List.of(source));

        assertThat(properties.feeds()).hasSize(1);
        assertThat(properties.feeds().get(0).name()).isEqualTo("OpenAI API Changelog");
        assertThat(properties.feeds().get(0).url()).isEqualTo("https://developers.openai.com/api/docs/changelog");
    }
}
