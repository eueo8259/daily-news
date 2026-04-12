package aidailynews.backend.digest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import aidailynews.backend.article.ArticleKeywordFilter;
import aidailynews.backend.article.ArticleLlmFilter;
import aidailynews.backend.article.ArticleRepository;
import aidailynews.backend.article.ArticleSelectionService;
import aidailynews.backend.config.DigestProperties;
import aidailynews.backend.discord.DiscordNotifier;
import aidailynews.backend.rss.RssArticle;
import aidailynews.backend.rss.RssCollector;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DailyDigestServiceTest {

    private static final DigestProperties DIGEST_PROPERTIES = new DigestProperties("0 0 9 * * *", "Asia/Seoul");

    @Mock
    private RssCollector rssCollector;

    @Mock
    private ArticleRepository articleRepository;

    @Mock
    private DiscordNotifier discordNotifier;

    @Test
    void savesOnlyNewArticlesAndSendsSelectedOnes() {
        DailyDigestService dailyDigestService = new DailyDigestService(
                rssCollector,
                articleRepository,
                new ArticleKeywordFilter(),
                new ArticleLlmFilter(),
                new ArticleSelectionService(),
                discordNotifier,
                DIGEST_PROPERTIES
        );

        ZoneId zoneId = ZoneId.of(DIGEST_PROPERTIES.zone());
        OffsetDateTime yesterdayPublishedAt = LocalDate.now(zoneId)
                .minusDays(1)
                .atTime(9, 0)
                .atZone(zoneId)
                .toOffsetDateTime();

        RssArticle rssArticle = new RssArticle(
                "GPT agent automation for developers",
                "https://example.com/article",
                "Code examples for AI workflow automation",
                yesterdayPublishedAt
        );

        when(rssCollector.collect()).thenReturn(List.of(rssArticle));
        when(articleRepository.existsByUrl(rssArticle.url())).thenReturn(false);
        when(articleRepository.saveAll(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(discordNotifier.notifySelectedArticles(any())).thenReturn(true);

        DigestRunResult result = dailyDigestService.run();

        assertThat(result.savedCount()).isEqualTo(1);
        assertThat(result.filteredCount()).isEqualTo(1);
        assertThat(result.selectedCount()).isEqualTo(1);
        assertThat(result.discordSent()).isTrue();
    }

    @Test
    void skipsAlreadySavedUrls() {
        DailyDigestService dailyDigestService = new DailyDigestService(
                rssCollector,
                articleRepository,
                new ArticleKeywordFilter(),
                new ArticleLlmFilter(),
                new ArticleSelectionService(),
                discordNotifier,
                DIGEST_PROPERTIES
        );

        ZoneId zoneId = ZoneId.of(DIGEST_PROPERTIES.zone());
        OffsetDateTime yesterdayPublishedAt = LocalDate.now(zoneId)
                .minusDays(1)
                .atTime(10, 0)
                .atZone(zoneId)
                .toOffsetDateTime();

        RssArticle rssArticle = new RssArticle(
                "GPT agent automation for developers",
                "https://example.com/article",
                "Code examples for AI workflow automation",
                yesterdayPublishedAt
        );

        when(rssCollector.collect()).thenReturn(List.of(rssArticle));
        when(articleRepository.existsByUrl(rssArticle.url())).thenReturn(true);

        DigestRunResult result = dailyDigestService.run();

        assertThat(result.savedCount()).isZero();
        assertThat(result.filteredCount()).isZero();
        assertThat(result.selectedCount()).isZero();
        verify(discordNotifier, never()).notifySelectedArticles(any());
    }

    @Test
    void ignoresArticlesThatWereNotPublishedYesterday() {
        DailyDigestService dailyDigestService = new DailyDigestService(
                rssCollector,
                articleRepository,
                new ArticleKeywordFilter(),
                new ArticleLlmFilter(),
                new ArticleSelectionService(),
                discordNotifier,
                DIGEST_PROPERTIES
        );

        ZoneId zoneId = ZoneId.of(DIGEST_PROPERTIES.zone());
        OffsetDateTime todayPublishedAt = LocalDate.now(zoneId)
                .atTime(9, 0)
                .atZone(zoneId)
                .toOffsetDateTime();
        OffsetDateTime twoDaysAgoPublishedAt = LocalDate.now(zoneId)
                .minusDays(2)
                .atTime(9, 0)
                .atZone(zoneId)
                .toOffsetDateTime();

        when(rssCollector.collect()).thenReturn(List.of(
                new RssArticle("Today article", "https://example.com/today", "today", todayPublishedAt),
                new RssArticle("Older article", "https://example.com/older", "older", twoDaysAgoPublishedAt)
        ));

        DigestRunResult result = dailyDigestService.run();

        assertThat(result.collectedCount()).isZero();
        assertThat(result.savedCount()).isZero();
        assertThat(result.filteredCount()).isZero();
        assertThat(result.selectedCount()).isZero();
        verify(discordNotifier, never()).notifySelectedArticles(any());
    }

    @Test
    void truncatesVeryLongSummaryBeforeSaving() {
        DailyDigestService dailyDigestService = new DailyDigestService(
                rssCollector,
                articleRepository,
                new ArticleKeywordFilter(),
                new ArticleLlmFilter(),
                new ArticleSelectionService(),
                discordNotifier,
                DIGEST_PROPERTIES
        );

        ZoneId zoneId = ZoneId.of(DIGEST_PROPERTIES.zone());
        OffsetDateTime yesterdayPublishedAt = LocalDate.now(zoneId)
                .minusDays(1)
                .atTime(9, 0)
                .atZone(zoneId)
                .toOffsetDateTime();

        String longSummary = "a".repeat(5000);
        RssArticle rssArticle = new RssArticle(
                "Long summary article",
                "https://example.com/long-summary",
                longSummary,
                yesterdayPublishedAt
        );

        when(rssCollector.collect()).thenReturn(List.of(rssArticle));
        when(articleRepository.existsByUrl(rssArticle.url())).thenReturn(false);
        when(articleRepository.saveAll(any())).thenAnswer(invocation -> invocation.getArgument(0));

        DigestRunResult result = dailyDigestService.run();

        assertThat(result.savedCount()).isEqualTo(1);
        @SuppressWarnings("unchecked")
        var savedArticles = (List<aidailynews.backend.article.Article>) org.mockito.Mockito.mockingDetails(articleRepository)
                .getInvocations()
                .stream()
                .filter(invocation -> invocation.getMethod().getName().equals("saveAll"))
                .findFirst()
                .orElseThrow()
                .getArgument(0);
        assertThat(savedArticles.getFirst().getSummary()).hasSize(3900);
    }
}
