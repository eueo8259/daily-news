package aidailynews.backend.digest;

import aidailynews.backend.article.Article;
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
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class DailyDigestService {

    private static final int MAX_SUMMARY_LENGTH = 3900;

    private final RssCollector rssCollector;
    private final ArticleRepository articleRepository;
    private final ArticleKeywordFilter articleKeywordFilter;
    private final ArticleLlmFilter articleLlmFilter;
    private final ArticleSelectionService articleSelectionService;
    private final DiscordNotifier discordNotifier;
    private final DigestProperties digestProperties;

    public DailyDigestService(
            RssCollector rssCollector,
            ArticleRepository articleRepository,
            ArticleKeywordFilter articleKeywordFilter,
            ArticleLlmFilter articleLlmFilter,
            ArticleSelectionService articleSelectionService,
            DiscordNotifier discordNotifier,
            DigestProperties digestProperties
    ) {
        this.rssCollector = rssCollector;
        this.articleRepository = articleRepository;
        this.articleKeywordFilter = articleKeywordFilter;
        this.articleLlmFilter = articleLlmFilter;
        this.articleSelectionService = articleSelectionService;
        this.discordNotifier = discordNotifier;
        this.digestProperties = digestProperties;
    }

    public DigestRunResult run() {
        List<RssArticle> collectedArticles = filterArticlesPublishedYesterday(rssCollector.collect());
        List<Article> savedArticles = saveNewArticles(collectedArticles);
        List<Article> filteredArticles = filterArticles(savedArticles);
        List<Article> selectedArticles = markSelected(filteredArticles);
        boolean discordSent = !selectedArticles.isEmpty() && discordNotifier.notifySelectedArticles(selectedArticles);

        return new DigestRunResult(
                collectedArticles.size(),
                savedArticles.size(),
                filteredArticles.size(),
                selectedArticles.size(),
                discordSent
        );
    }

    private List<RssArticle> filterArticlesPublishedYesterday(List<RssArticle> collectedArticles) {
        ZoneId zoneId = ZoneId.of(digestProperties.zone());
        LocalDate yesterday = LocalDate.now(zoneId).minusDays(1);

        return collectedArticles.stream()
                .filter(article -> article.publishedAt() != null)
                .filter(article -> article.publishedAt().atZoneSameInstant(zoneId).toLocalDate().isEqual(yesterday))
                .toList();
    }

    private List<Article> saveNewArticles(List<RssArticle> collectedArticles) {
        List<Article> newArticles = new ArrayList<>();
        OffsetDateTime collectedAt = OffsetDateTime.now();

        for (RssArticle rssArticle : collectedArticles) {
            if (rssArticle.url() == null || rssArticle.url().isBlank()) {
                continue;
            }
            if (articleRepository.existsByUrl(rssArticle.url().trim())) {
                continue;
            }

            newArticles.add(new Article(
                    sanitizeTitle(rssArticle.title()),
                    rssArticle.url().trim(),
                    sanitizeSummary(rssArticle.summary()),
                    rssArticle.publishedAt(),
                    collectedAt
            ));
        }

        return articleRepository.saveAll(newArticles);
    }

    private List<Article> filterArticles(List<Article> savedArticles) {
        List<Article> passedArticles = new ArrayList<>();

        for (Article article : savedArticles) {
            boolean passes = articleKeywordFilter.passes(article) && articleLlmFilter.isUsefulForDevelopers(article);
            article.markAiRelated(passes);
            if (passes) {
                passedArticles.add(article);
            }
        }

        articleRepository.saveAll(savedArticles);
        return passedArticles;
    }

    private List<Article> markSelected(List<Article> filteredArticles) {
        List<Article> selectedArticles = articleSelectionService.selectTopArticles(filteredArticles, 3);
        for (Article selectedArticle : selectedArticles) {
            selectedArticle.markSelected(true);
        }
        articleRepository.saveAll(selectedArticles);
        return selectedArticles;
    }

    private String sanitizeTitle(String title) {
        if (title == null || title.isBlank()) {
            return "Untitled";
        }
        return title.trim();
    }

    private String sanitizeSummary(String summary) {
        if (summary == null || summary.isBlank()) {
            return null;
        }

        String normalized = summary
                .replaceAll("<[^>]+>", " ")
                .replaceAll("\\s+", " ")
                .trim();

        if (normalized.length() <= MAX_SUMMARY_LENGTH) {
            return normalized;
        }

        return normalized.substring(0, MAX_SUMMARY_LENGTH);
    }
}
