package bookcommit.backend.article;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.OffsetDateTime;
import org.junit.jupiter.api.Test;

class ArticleKeywordFilterTest {

    private final ArticleKeywordFilter articleKeywordFilter = new ArticleKeywordFilter();

    @Test
    void passesWhenAiKeywordExistsAndInvestmentKeywordDoesNotExist() {
        Article article = new Article(
                "GPT coding workflow",
                "https://example.com/1",
                "How developers use AI agents in production",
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
}
