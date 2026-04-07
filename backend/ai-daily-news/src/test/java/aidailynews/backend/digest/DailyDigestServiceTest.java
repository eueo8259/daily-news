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
import aidailynews.backend.discord.DiscordNotifier;
import aidailynews.backend.rss.RssArticle;
import aidailynews.backend.rss.RssCollector;
import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DailyDigestServiceTest {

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
                discordNotifier
        );

        RssArticle rssArticle = new RssArticle(
                "GPT agent automation for developers",
                "https://example.com/article",
                "Code examples for AI workflow automation",
                OffsetDateTime.now().minusHours(1)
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
                discordNotifier
        );

        RssArticle rssArticle = new RssArticle(
                "GPT agent automation for developers",
                "https://example.com/article",
                "Code examples for AI workflow automation",
                OffsetDateTime.now()
        );

        when(rssCollector.collect()).thenReturn(List.of(rssArticle));
        when(articleRepository.existsByUrl(rssArticle.url())).thenReturn(true);

        DigestRunResult result = dailyDigestService.run();

        assertThat(result.savedCount()).isZero();
        assertThat(result.filteredCount()).isZero();
        assertThat(result.selectedCount()).isZero();
        verify(discordNotifier, never()).notifySelectedArticles(any());
    }
}
