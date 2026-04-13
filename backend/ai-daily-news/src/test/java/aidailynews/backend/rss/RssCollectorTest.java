package aidailynews.backend.rss;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import aidailynews.backend.config.RssProperties;
import aidailynews.backend.config.RssProperties.FeedSource;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class RssCollectorTest {

    @Test
    void collectsArticlesFromSupportedOfficialHtmlSources() {
        RestClient.Builder restClientBuilder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(restClientBuilder).build();
        server.expect(requestTo("https://openai.com/ko-KR/news/research/"))
                .andRespond(withSuccess("""
                        <html>
                          <body>
                            <article>
                              <time datetime="2025-04-09T09:00:00Z">Apr 9, 2025</time>
                              <a href="/index/how-we-monitor-internal-coding-agents-misalignment/">How we monitor internal coding agents for misalignment</a>
                              <a href="/news/research/">Research</a>
                            </article>
                          </body>
                        </html>
                        """, MediaType.TEXT_HTML));
        server.expect(requestTo("https://www.anthropic.com/research"))
                .andRespond(withSuccess("""
                        <html>
                          <body>
                            <section>
                              <div class="card">
                                <time datetime="2025-04-08">Apr 8, 2025</time>
                                <a href="/research/how-ai-is-transforming-work-at-anthropic">How AI is transforming work at Anthropic</a>
                                <a href="/research">Research</a>
                              </div>
                            </section>
                          </body>
                        </html>
                        """, MediaType.TEXT_HTML));

        RestClient restClient = restClientBuilder.build();
        RssCollector collector = new RssCollector(
                new RssProperties(List.of(
                        new FeedSource("OpenAI Research", "https://openai.com/ko-KR/news/research/"),
                        new FeedSource("Anthropic Research", "https://www.anthropic.com/research")
                )),
                new OfficialHtmlCollector(restClient)
        );

        List<RssArticle> articles = collector.collect();

        assertThat(articles).hasSize(2);
        assertThat(articles)
                .extracting(RssArticle::sourceName)
                .containsExactly("OpenAI Research", "Anthropic Research");
        assertThat(articles)
                .extracting(RssArticle::url)
                .containsExactly(
                        "https://openai.com/index/how-we-monitor-internal-coding-agents-misalignment/",
                        "https://www.anthropic.com/research/how-ai-is-transforming-work-at-anthropic"
                );
        server.verify();
    }

    @Test
    void continuesWhenOneOfficialSourceFails() {
        RestClient.Builder restClientBuilder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(restClientBuilder).build();
        server.expect(requestTo("https://openai.com/ko-KR/news/research/"))
                .andRespond(withServerError());
        server.expect(requestTo("https://www.anthropic.com/research"))
                .andRespond(withSuccess("""
                        <html>
                          <body>
                            <article>
                              <time datetime="2025-04-08">Apr 8, 2025</time>
                              <a href="/research/how-ai-is-transforming-work-at-anthropic">How AI is transforming work at Anthropic</a>
                            </article>
                          </body>
                        </html>
                        """, MediaType.TEXT_HTML));

        RestClient restClient = restClientBuilder.build();
        RssCollector collector = new RssCollector(
                new RssProperties(List.of(
                        new FeedSource("OpenAI Research", "https://openai.com/ko-KR/news/research/"),
                        new FeedSource("Anthropic Research", "https://www.anthropic.com/research")
                )),
                new OfficialHtmlCollector(restClient)
        );

        List<RssArticle> articles = collector.collect();

        assertThat(articles).hasSize(1);
        assertThat(articles.getFirst().sourceName()).isEqualTo("Anthropic Research");
        server.verify();
    }

    @Test
    void collectsArticlesFromOfficialBlogSources() {
        RestClient.Builder restClientBuilder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(restClientBuilder).build();
        server.expect(requestTo("https://openai.com/news/"))
                .andRespond(withSuccess("""
                        <html>
                          <body>
                            <section>
                              <article>
                                <time datetime="2026-04-10T09:00:00Z">Apr 10, 2026</time>
                                <a href="/index/next-phase-of-enterprise-ai/">The next phase of enterprise AI</a>
                              </article>
                            </section>
                          </body>
                        </html>
                        """, MediaType.TEXT_HTML));
        server.expect(requestTo("https://www.anthropic.com/news"))
                .andRespond(withSuccess("""
                        <html>
                          <body>
                            <section>
                              <a href="/news">News</a>
                              <article>
                                <time datetime="2026-04-09T09:00:00Z">Apr 9, 2026</time>
                                <a href="/news/prompting-practices">Prompting practices</a>
                              </article>
                            </section>
                          </body>
                        </html>
                        """, MediaType.TEXT_HTML));

        RestClient restClient = restClientBuilder.build();
        RssCollector collector = new RssCollector(
                new RssProperties(List.of(
                        new FeedSource("OpenAI News", "https://openai.com/news/"),
                        new FeedSource("Anthropic News", "https://www.anthropic.com/news")
                )),
                new OfficialHtmlCollector(restClient)
        );

        List<RssArticle> articles = collector.collect();

        assertThat(articles).hasSize(2);
        assertThat(articles)
                .extracting(RssArticle::url)
                .containsExactly(
                        "https://openai.com/index/next-phase-of-enterprise-ai/",
                        "https://www.anthropic.com/news/prompting-practices"
                );
        server.verify();
    }
}
