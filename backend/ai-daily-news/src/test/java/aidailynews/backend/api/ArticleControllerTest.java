package aidailynews.backend.api;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doNothing;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import aidailynews.backend.article.LikedArticleService;
import aidailynews.backend.article.LikedArticleService.LikedArticleSnapshot;
import aidailynews.backend.article.LikedArticleService.SaveLikedArticleCommand;
import aidailynews.backend.article.OfficialArticleService;
import aidailynews.backend.article.OfficialArticleService.OfficialArticle;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ArticleController.class)
class ArticleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OfficialArticleService officialArticleService;

    @MockBean
    private LikedArticleService likedArticleService;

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
        when(likedArticleService.findLikedUrls(List.of("https://openai.com/index/how-we-monitor-internal-coding-agents-misalignment/")))
                .thenReturn(Set.of("https://openai.com/index/how-we-monitor-internal-coding-agents-misalignment/"));

        mockMvc.perform(get("/api/articles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].provider").value("OpenAI"))
                .andExpect(jsonPath("$[0].contentType").value("Research"))
                .andExpect(jsonPath("$[0].title").value("How we monitor internal coding agents for misalignment"))
                .andExpect(jsonPath("$[0].source").value("OpenAI Research"))
                .andExpect(jsonPath("$[0].summary").value("Latest research article."))
                .andExpect(jsonPath("$[0].url").value("https://openai.com/index/how-we-monitor-internal-coding-agents-misalignment/"))
                .andExpect(jsonPath("$[0].publishedAt").value("2026-04-09T10:15:30+09:00"))
                .andExpect(jsonPath("$[0].liked").value(true));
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
        when(likedArticleService.findLikedUrls(List.of("https://openai.com/index/today-article/", "https://www.anthropic.com/news/older-article")))
                .thenReturn(Set.of());

        mockMvc.perform(get("/api/articles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("Today article"))
                .andExpect(jsonPath("$[1].title").value("Older article"));
    }

    @Test
    void returnsLikedArticles() throws Exception {
        when(likedArticleService.listLikedArticles()).thenReturn(List.of(
                new LikedArticleSnapshot(
                        "Anthropic",
                        "Research",
                        "How AI is transforming work at Anthropic",
                        "Anthropic Research",
                        "Research article",
                        "https://www.anthropic.com/research/how-ai-is-transforming-work-at-anthropic",
                        OffsetDateTime.parse("2026-04-01T10:00:00Z"),
                        OffsetDateTime.parse("2026-04-12T10:00:00Z")
                )
        ));

        mockMvc.perform(get("/api/articles/liked"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].provider").value("Anthropic"))
                .andExpect(jsonPath("$[0].contentType").value("Research"))
                .andExpect(jsonPath("$[0].likedAt").value("2026-04-12T10:00:00Z"));
    }

    @Test
    void savesLikedArticles() throws Exception {
        when(likedArticleService.saveLike(org.mockito.ArgumentMatchers.any(SaveLikedArticleCommand.class)))
                .thenReturn(new LikedArticleSnapshot(
                        "OpenAI",
                        "News",
                        "The next phase of enterprise AI",
                        "OpenAI News",
                        "News article",
                        "https://openai.com/index/next-phase-of-enterprise-ai/",
                        OffsetDateTime.parse("2026-04-08T10:00:00Z"),
                        OffsetDateTime.parse("2026-04-13T10:00:00Z")
                ));

        mockMvc.perform(post("/api/articles/liked")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "provider": "OpenAI",
                                  "contentType": "News",
                                  "title": "The next phase of enterprise AI",
                                  "source": "OpenAI News",
                                  "summary": "News article",
                                  "url": "https://openai.com/index/next-phase-of-enterprise-ai/",
                                  "publishedAt": "2026-04-08T10:00:00Z"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.url").value("https://openai.com/index/next-phase-of-enterprise-ai/"));
    }

    @Test
    void removesLikedArticles() throws Exception {
        doNothing().when(likedArticleService).removeLike("https://openai.com/index/next-phase-of-enterprise-ai/");

        mockMvc.perform(delete("/api/articles/liked")
                        .param("url", "https://openai.com/index/next-phase-of-enterprise-ai/"))
                .andExpect(status().isOk());
    }
}
