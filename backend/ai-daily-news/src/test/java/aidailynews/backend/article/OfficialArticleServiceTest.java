package aidailynews.backend.article;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import aidailynews.backend.rss.RssArticle;
import aidailynews.backend.rss.RssCollector;
import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OfficialArticleServiceTest {

    @Mock
    private RssCollector rssCollector;

    @Test
    void returnsDeduplicatedArticlesSortedByPublishedDateDesc() {
        OfficialArticleService service = new OfficialArticleService(rssCollector);

        when(rssCollector.collect()).thenReturn(List.of(
                new RssArticle("OpenAI API Changelog", "Older title", "https://example.com/older", "older", OffsetDateTime.parse("2026-04-08T10:00:00Z")),
                new RssArticle("Anthropic API Release Notes", "Newer title", "https://example.com/newer", "newer", OffsetDateTime.parse("2026-04-09T10:00:00Z")),
                new RssArticle("OpenAI API Changelog", "Duplicate newer", "https://example.com/newer", "duplicate", OffsetDateTime.parse("2026-04-09T10:00:00Z"))
        ));

        List<OfficialArticleService.OfficialArticle> articles = service.fetchArticles();

        assertThat(articles).hasSize(2);
        assertThat(articles.get(0).title()).isEqualTo("Newer title");
        assertThat(articles.get(0).provider()).isEqualTo("Anthropic");
        assertThat(articles.get(0).contentType()).isEqualTo("News");
        assertThat(articles.get(1).title()).isEqualTo("Older title");
    }

    @Test
    void sanitizesMissingSummaryAndSourceName() {
        OfficialArticleService service = new OfficialArticleService(rssCollector);

        when(rssCollector.collect()).thenReturn(List.of(
                new RssArticle(null, null, "https://example.com/article", null, null)
        ));

        List<OfficialArticleService.OfficialArticle> articles = service.fetchArticles();

        assertThat(articles).singleElement()
                .satisfies(article -> {
                    assertThat(article.source()).isEqualTo("Official docs");
                    assertThat(article.provider()).isEqualTo("OpenAI");
                    assertThat(article.contentType()).isEqualTo("News");
                    assertThat(article.title()).isEqualTo("Untitled");
                    assertThat(article.summary()).isEqualTo("No summary available.");
                });
    }

    @Test
    void classifiesResearchUrlsSeparately() {
        OfficialArticleService service = new OfficialArticleService(rssCollector);

        when(rssCollector.collect()).thenReturn(List.of(
                new RssArticle("OpenAI Research", "Research post", "https://openai.com/ko-KR/news/research/some-post/", "post", OffsetDateTime.now())
        ));

        List<OfficialArticleService.OfficialArticle> articles = service.fetchArticles();

        assertThat(articles.getFirst().contentType()).isEqualTo("Research");
    }

    @Test
    void truncatesVeryLongSummary() {
        OfficialArticleService service = new OfficialArticleService(rssCollector);
        String longSummary = "a".repeat(5000);

        when(rssCollector.collect()).thenReturn(List.of(
                new RssArticle("OpenAI API Changelog", "Long summary article", "https://example.com/article", longSummary, OffsetDateTime.now())
        ));

        List<OfficialArticleService.OfficialArticle> articles = service.fetchArticles();

        assertThat(articles.getFirst().summary()).hasSize(3900);
    }

    @Test
    void classifiesAnthropicNewsAsNews() {
        OfficialArticleService service = new OfficialArticleService(rssCollector);

        when(rssCollector.collect()).thenReturn(List.of(
                new RssArticle(
                        "Anthropic News",
                        "How AI is transforming work at Anthropic",
                        "https://www.anthropic.com/news/how-ai-is-transforming-work-at-anthropic",
                        "news",
                        OffsetDateTime.now()
                )
        ));

        List<OfficialArticleService.OfficialArticle> articles = service.fetchArticles();

        assertThat(articles.getFirst().contentType()).isEqualTo("News");
        assertThat(articles.getFirst().provider()).isEqualTo("Anthropic");
    }
}
