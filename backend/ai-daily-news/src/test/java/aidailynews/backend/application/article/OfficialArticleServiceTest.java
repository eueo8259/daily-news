package aidailynews.backend.application.article;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import aidailynews.backend.domain.article.OfficialArticle;
import aidailynews.backend.infrastructure.collection.CollectedArticle;
import aidailynews.backend.infrastructure.collection.OfficialSourceCollector;
import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OfficialArticleServiceTest {

    private static final Clock FIXED_CLOCK = Clock.fixed(
            Instant.parse("2026-04-13T00:00:00Z"),
            ZoneId.of("Asia/Seoul")
    );

    @Mock
    private OfficialSourceCollector officialSourceCollector;

    @Test
    void returnsDeduplicatedArticlesSortedByPublishedDateDesc() {
        OfficialArticleService service = new OfficialArticleService(officialSourceCollector, FIXED_CLOCK);

        when(officialSourceCollector.collect()).thenReturn(List.of(
                new CollectedArticle("OpenAI News", "Older title", "https://example.com/older", "older", OffsetDateTime.parse("2026-04-08T10:00:00Z")),
                new CollectedArticle("Anthropic News", "Newer title", "https://example.com/newer", "newer", OffsetDateTime.parse("2026-04-09T10:00:00Z")),
                new CollectedArticle("OpenAI News", "Duplicate newer", "https://example.com/newer", "duplicate", OffsetDateTime.parse("2026-04-09T10:00:00Z"))
        ));

        List<OfficialArticle> articles = service.fetchArticles();

        assertThat(articles).hasSize(2);
        assertThat(articles.get(0).title()).isEqualTo("Newer title");
        assertThat(articles.get(0).provider()).isEqualTo("Anthropic");
        assertThat(articles.get(0).contentType()).isEqualTo("News");
        assertThat(articles.get(1).title()).isEqualTo("Older title");
    }

    @Test
    void sanitizesMissingSummaryAndSourceName() {
        OfficialArticleService service = new OfficialArticleService(officialSourceCollector, FIXED_CLOCK);

        when(officialSourceCollector.collect()).thenReturn(List.of(
                new CollectedArticle(null, null, "https://example.com/article", null, OffsetDateTime.parse("2026-04-10T00:00:00Z"))
        ));

        List<OfficialArticle> articles = service.fetchArticles();

        assertThat(articles).singleElement()
                .satisfies(article -> {
                    assertThat(article.source()).isEqualTo("Official article");
                    assertThat(article.provider()).isEqualTo("OpenAI");
                    assertThat(article.contentType()).isEqualTo("News");
                    assertThat(article.title()).isEqualTo("Untitled");
                    assertThat(article.summary()).isEqualTo("No summary available.");
                });
    }

    @Test
    void classifiesResearchUrlsSeparately() {
        OfficialArticleService service = new OfficialArticleService(officialSourceCollector, FIXED_CLOCK);

        when(officialSourceCollector.collect()).thenReturn(List.of(
                new CollectedArticle("OpenAI Research", "Research post", "https://openai.com/ko-KR/news/research/some-post/", "post", OffsetDateTime.now())
        ));

        List<OfficialArticle> articles = service.fetchArticles();

        assertThat(articles.getFirst().contentType()).isEqualTo("Research");
    }

    @Test
    void truncatesVeryLongSummary() {
        OfficialArticleService service = new OfficialArticleService(officialSourceCollector, FIXED_CLOCK);
        String longSummary = "a".repeat(5000);

        when(officialSourceCollector.collect()).thenReturn(List.of(
                new CollectedArticle("OpenAI API Changelog", "Long summary article", "https://example.com/article", longSummary, OffsetDateTime.now())
        ));

        List<OfficialArticle> articles = service.fetchArticles();

        assertThat(articles.getFirst().summary()).hasSize(3900);
    }

    @Test
    void classifiesAnthropicNewsAsNews() {
        OfficialArticleService service = new OfficialArticleService(officialSourceCollector, FIXED_CLOCK);

        when(officialSourceCollector.collect()).thenReturn(List.of(
                new CollectedArticle(
                        "Anthropic News",
                        "How AI is transforming work at Anthropic",
                        "https://www.anthropic.com/news/how-ai-is-transforming-work-at-anthropic",
                        "news",
                        OffsetDateTime.now()
                )
        ));

        List<OfficialArticle> articles = service.fetchArticles();

        assertThat(articles.getFirst().contentType()).isEqualTo("News");
        assertThat(articles.getFirst().provider()).isEqualTo("Anthropic");
    }

    @Test
    void excludesArticlesOlderThanSixMonthsOrWithoutDate() {
        OfficialArticleService service = new OfficialArticleService(officialSourceCollector, FIXED_CLOCK);

        when(officialSourceCollector.collect()).thenReturn(List.of(
                new CollectedArticle("OpenAI Research", "Fresh", "https://example.com/fresh", "fresh", OffsetDateTime.parse("2026-04-01T10:00:00Z")),
                new CollectedArticle("OpenAI Research", "Too old", "https://example.com/old", "old", OffsetDateTime.parse("2025-09-01T10:00:00Z")),
                new CollectedArticle("OpenAI Research", "Missing date", "https://example.com/missing", "missing", null)
        ));

        List<OfficialArticle> articles = service.fetchArticles();

        assertThat(articles).extracting(OfficialArticle::title)
                .containsExactly("Fresh");
    }

    @Test
    void infersPublishedDateFromEnglishTitleWhenMissing() {
        OfficialArticleService service = new OfficialArticleService(officialSourceCollector, FIXED_CLOCK);

        when(officialSourceCollector.collect()).thenReturn(List.of(
                new CollectedArticle(
                        "Anthropic Research",
                        "Apr 9, 2026 Policy Trustworthy agents in practice",
                        "https://www.anthropic.com/research/trustworthy-agents",
                        "summary",
                        null
                )
        ));

        List<OfficialArticle> articles = service.fetchArticles();

        assertThat(articles).singleElement()
                .satisfies(article -> assertThat(article.publishedAt()).isNotNull());
    }

    @Test
    void infersPublishedDateFromKoreanTitleWhenMissing() {
        OfficialArticleService service = new OfficialArticleService(officialSourceCollector, FIXED_CLOCK);

        when(officialSourceCollector.collect()).thenReturn(List.of(
                new CollectedArticle(
                        "OpenAI Research",
                        "연구 노트 2026년 3월 4일",
                        "https://openai.com/index/extending-single-minus-amplitudes-to-gravitons/",
                        "summary",
                        null
                )
        ));

        List<OfficialArticle> articles = service.fetchArticles();

        assertThat(articles).singleElement()
                .satisfies(article -> assertThat(article.publishedAt()).isNotNull());
    }
}
