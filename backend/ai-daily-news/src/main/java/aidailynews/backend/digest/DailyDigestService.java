package aidailynews.backend.digest;

import aidailynews.backend.article.Article;
import aidailynews.backend.article.ArticleKeywordFilter;
import aidailynews.backend.article.ArticleLlmFilter;
import aidailynews.backend.article.ArticleRepository;
import aidailynews.backend.article.ArticleSelectionService;
import aidailynews.backend.discord.DiscordNotifier;
import aidailynews.backend.rss.RssArticle;
import aidailynews.backend.rss.RssCollector;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class DailyDigestService {

    private final RssCollector rssCollector;
    private final ArticleRepository articleRepository;
    private final ArticleKeywordFilter articleKeywordFilter;
    private final ArticleLlmFilter articleLlmFilter;
    private final ArticleSelectionService articleSelectionService;
    private final DiscordNotifier discordNotifier;

    public DailyDigestService(
            RssCollector rssCollector,
            ArticleRepository articleRepository,
            ArticleKeywordFilter articleKeywordFilter,
            ArticleLlmFilter articleLlmFilter,
            ArticleSelectionService articleSelectionService,
            DiscordNotifier discordNotifier
    ) {
        this.rssCollector = rssCollector;
        this.articleRepository = articleRepository;
        this.articleKeywordFilter = articleKeywordFilter;
        this.articleLlmFilter = articleLlmFilter;
        this.articleSelectionService = articleSelectionService;
        this.discordNotifier = discordNotifier;
    }

    public DigestRunResult run() {
        List<RssArticle> collectedArticles = rssCollector.collect();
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
                    rssArticle.title(),
                    rssArticle.url().trim(),
                    rssArticle.summary(),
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
}
