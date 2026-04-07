package aidailynews.backend.article;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.OffsetDateTime;
import org.junit.jupiter.api.Test;

class ArticleKeywordFilterTest {

    private final ArticleKeywordFilter articleKeywordFilter = new ArticleKeywordFilter();

    @Test
    void passesWhenAiKeywordExistsAndInvestmentKeywordDoesNotExist() {
        Article article = new Article(
                "How OpenAI engineers use coding agents in their workflow",
                "https://example.com/1",
                "A practical guide to evals, tool calling, and developer workflows",
                OffsetDateTime.now(),
                OffsetDateTime.now()
        );

        assertThat(articleKeywordFilter.passes(article)).isTrue();
    }

    @Test
    void failsWhenInvestmentKeywordExists() {
        Article article = new Article(
                "AI startup funding round",
                "https://example.com/2",
                "Latest funding and valuation updates",
                OffsetDateTime.now(),
                OffsetDateTime.now()
        );

        assertThat(articleKeywordFilter.passes(article)).isFalse();
    }

    @Test
    void failsWhenArticleIsAboutFinancialResults() {
        Article article = new Article(
                "OpenAI partner reports quarterly revenue growth from AI products",
                "https://example.com/3",
                "A market analysis focused on revenue, investors, and valuation",
                OffsetDateTime.now(),
                OffsetDateTime.now()
        );

        assertThat(articleKeywordFilter.passes(article)).isFalse();
    }
}
