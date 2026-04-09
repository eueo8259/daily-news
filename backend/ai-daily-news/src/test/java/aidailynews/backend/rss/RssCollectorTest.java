package aidailynews.backend.rss;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import aidailynews.backend.config.RssProperties;
import aidailynews.backend.config.RssProperties.FeedSource;
import aidailynews.backend.config.RssProperties.FeedTier;
import aidailynews.backend.config.RssProperties.FeedType;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class RssCollectorTest {

    @Test
    void collectsArticlesFromRssSourcesOnly() {
        RestClient.Builder restClientBuilder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(restClientBuilder).build();
        server.expect(requestTo("https://example.com/feed.xml"))
                .andRespond(withSuccess("""
                        <rss version="2.0">
                          <channel>
                            <item>
                              <title>OpenAI ships a new agent SDK</title>
                              <link>https://example.com/openai-agent-sdk</link>
                              <description>Agent workflow updates for developers</description>
                              <pubDate>Wed, 09 Apr 2025 09:00:00 GMT</pubDate>
                            </item>
                          </channel>
                        </rss>
                        """, MediaType.APPLICATION_XML));

        RssCollector collector = new RssCollector(
                restClientBuilder.build(),
                new RssProperties(List.of(
                        new FeedSource("Example RSS", "https://example.com/feed.xml", FeedType.RSS, FeedTier.OFFICIAL),
                        new FeedSource("Example HTML", "https://example.com/news", FeedType.HTML, FeedTier.NEWS)
                ))
        );

        List<RssArticle> articles = collector.collect();

        assertThat(articles).hasSize(1);
        assertThat(articles.get(0).title()).isEqualTo("OpenAI ships a new agent SDK");
        assertThat(articles.get(0).url()).isEqualTo("https://example.com/openai-agent-sdk");
        server.verify();
    }

    @Test
    void continuesWhenOneFeedFails() {
        RestClient.Builder restClientBuilder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(restClientBuilder).build();
        server.expect(requestTo("https://example.com/failing.xml"))
                .andRespond(withServerError());
        server.expect(requestTo("https://example.com/atom.xml"))
                .andRespond(withSuccess("""
                        <feed xmlns="http://www.w3.org/2005/Atom">
                          <entry>
                            <title>Claude release notes</title>
                            <link href="https://example.com/claude-release" rel="alternate" />
                            <summary>New model update for coding workflows</summary>
                            <updated>2025-04-09T09:30:00Z</updated>
                          </entry>
                        </feed>
                        """, MediaType.APPLICATION_XML));

        RssCollector collector = new RssCollector(
                restClientBuilder.build(),
                new RssProperties(List.of(
                        new FeedSource("Broken Feed", "https://example.com/failing.xml", FeedType.RSS, FeedTier.NEWS),
                        new FeedSource("Atom Feed", "https://example.com/atom.xml", FeedType.RSS, FeedTier.OFFICIAL)
                ))
        );

        List<RssArticle> articles = collector.collect();

        assertThat(articles).hasSize(1);
        assertThat(articles.get(0).title()).isEqualTo("Claude release notes");
        assertThat(articles.get(0).url()).isEqualTo("https://example.com/claude-release");
        server.verify();
    }
}
