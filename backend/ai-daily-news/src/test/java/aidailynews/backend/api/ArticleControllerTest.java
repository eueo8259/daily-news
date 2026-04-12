package aidailynews.backend.api;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import aidailynews.backend.article.OfficialArticleService;
import aidailynews.backend.article.OfficialArticleService.OfficialArticle;
import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ArticleController.class)
class ArticleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OfficialArticleService officialArticleService;

    @Test
    void returnsCollectedArticleCards() throws Exception {
        OfficialArticle article = new OfficialArticle(
                "OpenAI",
                "Research",
                "OpenAI Research",
                "How we monitor internal coding agents for misalignment",
                "https://openai.com/index/how-we-monitor-internal-coding-agents-misalignment/",
                "Latest research article.",
                OffsetDateTime.parse("2026-04-09T10:15:30+09:00")
        );

        when(officialArticleService.fetchArticles()).thenReturn(List.of(article));

        mockMvc.perform(get("/api/articles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].provider").value("OpenAI"))
                .andExpect(jsonPath("$[0].contentType").value("Research"))
                .andExpect(jsonPath("$[0].title").value("How we monitor internal coding agents for misalignment"))
                .andExpect(jsonPath("$[0].source").value("OpenAI Research"))
                .andExpect(jsonPath("$[0].summary").value("Latest research article."))
                .andExpect(jsonPath("$[0].url").value("https://openai.com/index/how-we-monitor-internal-coding-agents-misalignment/"))
                .andExpect(jsonPath("$[0].publishedAt").value("2026-04-09T10:15:30+09:00"));
    }

    @Test
    void returnsAllCollectedArticlesWithoutDateFiltering() throws Exception {
        OfficialArticle olderArticle = new OfficialArticle(
                "Anthropic",
                "News",
                "Anthropic News",
                "Older article",
                "https://www.anthropic.com/news/older-article",
                "Older article",
                OffsetDateTime.now().minusDays(2)
        );
        OfficialArticle todayArticle = new OfficialArticle(
                "OpenAI",
                "Research",
                "OpenAI Research",
                "Today article",
                "https://openai.com/index/today-article/",
                "Today article",
                OffsetDateTime.now()
        );

        when(officialArticleService.fetchArticles()).thenReturn(List.of(todayArticle, olderArticle));

        mockMvc.perform(get("/api/articles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("Today article"))
                .andExpect(jsonPath("$[1].title").value("Older article"));
    }
}
