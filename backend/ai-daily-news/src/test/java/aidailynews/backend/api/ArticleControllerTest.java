package aidailynews.backend.api;

import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import aidailynews.backend.article.Article;
import aidailynews.backend.article.ArticleRepository;
import aidailynews.backend.config.DigestProperties;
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
    private ArticleRepository articleRepository;

    @MockBean
    private DigestProperties digestProperties;

    @Test
    void returnsCollectedArticleCardsWithDerivedFields() throws Exception {
        when(digestProperties.zone()).thenReturn("Asia/Seoul");

        Article article = new Article(
                "Getting started with GPT agent workflows",
                "https://openai.com/blog/agents-guide",
                "<p>Introduction to agent workflows for developers.</p>",
                OffsetDateTime.now().minusDays(1),
                OffsetDateTime.parse("2026-04-09T11:00:00+09:00")
        );

        when(articleRepository.findAllByOrderByPublishedAtDescCollectedAtDesc())
                .thenReturn(List.of(article));

        mockMvc.perform(get("/api/articles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Getting started with GPT agent workflows"))
                .andExpect(jsonPath("$[0].source").value("openai.com"))
                .andExpect(jsonPath("$[0].topic").value("Agents & Workflow"))
                .andExpect(jsonPath("$[0].level").value("Beginner"))
                .andExpect(jsonPath("$[0].summary").value("Introduction to agent workflows for developers."))
                .andExpect(jsonPath("$[0].url").value("https://openai.com/blog/agents-guide"))
                .andExpect(jsonPath("$[0].saved").value(false));
    }

    @Test
    void returnsSavedArticles() throws Exception {
        when(digestProperties.zone()).thenReturn("Asia/Seoul");

        Article article = new Article(
                "API integration guide",
                "https://openai.com/blog/api-guide",
                "Integration guide for developers",
                OffsetDateTime.parse("2026-04-09T10:15:30+09:00"),
                OffsetDateTime.parse("2026-04-09T11:00:00+09:00")
        );
        article.markSelected(true);
        article.markSaved(true);

        when(articleRepository.findByIsSavedTrueOrderByPublishedAtDescCollectedAtDesc())
                .thenReturn(List.of(article));

        mockMvc.perform(get("/api/articles/saved"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].saved").value(true))
                .andExpect(jsonPath("$[0].topic").value("API & Tooling"));
    }

    @Test
    void savesArticleOnRequest() throws Exception {
        when(digestProperties.zone()).thenReturn("Asia/Seoul");

        Article article = new Article(
                "Advanced reasoning benchmark",
                "https://example.com/reasoning",
                "Advanced evaluation benchmark for reasoning models",
                OffsetDateTime.parse("2026-04-09T10:15:30+09:00"),
                OffsetDateTime.parse("2026-04-09T11:00:00+09:00")
        );

        when(articleRepository.findById(1L)).thenReturn(java.util.Optional.of(article));
        when(articleRepository.save(article)).thenAnswer(invocation -> invocation.getArgument(0));

        mockMvc.perform(post("/api/articles/1/save").contentType(APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.saved").value(true))
                .andExpect(jsonPath("$.level").value("Advanced"));
    }

    @Test
    void unsavesArticleOnRequest() throws Exception {
        when(digestProperties.zone()).thenReturn("Asia/Seoul");

        Article article = new Article(
                "Developer workflow",
                "https://example.com/workflow",
                "Workflow article for developers",
                OffsetDateTime.parse("2026-04-09T10:15:30+09:00"),
                OffsetDateTime.parse("2026-04-09T11:00:00+09:00")
        );
        article.markSaved(true);

        when(articleRepository.findById(1L)).thenReturn(java.util.Optional.of(article));
        when(articleRepository.save(article)).thenAnswer(invocation -> invocation.getArgument(0));

        mockMvc.perform(delete("/api/articles/1/save"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.saved").value(false));
    }

    @Test
    void excludesArticlesOutsideYesterdayWindow() throws Exception {
        when(digestProperties.zone()).thenReturn("Asia/Seoul");

        Article yesterdayArticle = new Article(
                "Yesterday article",
                "https://example.com/yesterday",
                "Visible article",
                OffsetDateTime.now().minusDays(1),
                OffsetDateTime.now()
        );
        Article todayArticle = new Article(
                "Today article",
                "https://example.com/today",
                "Hidden article",
                OffsetDateTime.now(),
                OffsetDateTime.now()
        );

        when(articleRepository.findAllByOrderByPublishedAtDescCollectedAtDesc())
                .thenReturn(List.of(todayArticle, yesterdayArticle));

        mockMvc.perform(get("/api/articles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Yesterday article"));
    }
}
