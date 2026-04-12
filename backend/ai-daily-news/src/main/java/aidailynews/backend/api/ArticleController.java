package aidailynews.backend.api;

import static org.springframework.http.HttpStatus.NOT_FOUND;

import aidailynews.backend.article.Article;
import aidailynews.backend.article.ArticleRepository;
import aidailynews.backend.config.DigestProperties;
import java.net.URI;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Locale;
import java.time.ZoneId;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@CrossOrigin(origins = {
        "http://localhost:5173",
        "http://127.0.0.1:5173"
})
@RestController
@RequestMapping("/api/articles")
public class ArticleController {

    private final ArticleRepository articleRepository;
    private final DigestProperties digestProperties;

    public ArticleController(ArticleRepository articleRepository, DigestProperties digestProperties) {
        this.articleRepository = articleRepository;
        this.digestProperties = digestProperties;
    }

    @GetMapping
    public List<ArticleCardResponse> listArticles() {
        ZoneId zoneId = ZoneId.of(digestProperties.zone());
        LocalDate yesterday = LocalDate.now(zoneId).minusDays(1);

        return articleRepository.findAllByOrderByPublishedAtDescCollectedAtDesc().stream()
                .filter(article -> article.getPublishedAt() != null)
                .filter(article -> article.getPublishedAt().atZoneSameInstant(zoneId).toLocalDate().isEqual(yesterday))
                .map(ArticleCardResponse::from)
                .toList();
    }

    @GetMapping("/saved")
    public List<ArticleCardResponse> listSavedArticles() {
        return articleRepository.findByIsSavedTrueOrderByPublishedAtDescCollectedAtDesc().stream()
                .map(ArticleCardResponse::from)
                .toList();
    }

    @PostMapping("/{articleId}/save")
    public ResponseEntity<ArticleCardResponse> saveArticle(@PathVariable Long articleId) {
        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Article not found"));

        article.markSaved(true);
        Article savedArticle = articleRepository.save(article);
        return ResponseEntity.ok(ArticleCardResponse.from(savedArticle));
    }

    @DeleteMapping("/{articleId}/save")
    public ResponseEntity<ArticleCardResponse> unsaveArticle(@PathVariable Long articleId) {
        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Article not found"));

        article.markSaved(false);
        Article savedArticle = articleRepository.save(article);
        return ResponseEntity.ok(ArticleCardResponse.from(savedArticle));
    }

    record ArticleCardResponse(
            Long id,
            String title,
            String source,
            String topic,
            String level,
            String summary,
            String url,
            OffsetDateTime publishedAt,
            boolean saved
    ) {
        private static ArticleCardResponse from(Article article) {
            return new ArticleCardResponse(
                    article.getId(),
                    article.getTitle(),
                    extractSource(article.getUrl()),
                    inferTopic(article),
                    inferLevel(article),
                    sanitizeSummary(article.getSummary()),
                    article.getUrl(),
                    article.getPublishedAt(),
                    article.isSaved()
            );
        }

        private static String extractSource(String rawUrl) {
            if (rawUrl == null || rawUrl.isBlank()) {
                return "Unknown";
            }

            try {
                String host = URI.create(rawUrl).getHost();
                if (host == null || host.isBlank()) {
                    return "Unknown";
                }
                return host.replaceFirst("^www\\.", "");
            } catch (IllegalArgumentException exception) {
                return "Unknown";
            }
        }

        private static String inferTopic(Article article) {
            String text = normalize(article);
            if (containsAny(text, "agent", "agents", "workflow", "automation")) {
                return "Agents & Workflow";
            }
            if (containsAny(text, "api", "sdk", "tool calling", "function calling", "integration")) {
                return "API & Tooling";
            }
            if (containsAny(text, "model", "llm", "gpt", "claude", "reasoning")) {
                return "Models";
            }
            return "AI Updates";
        }

        private static String inferLevel(Article article) {
            String text = normalize(article);
            if (containsAny(text, "getting started", "beginner", "introduction", "intro", "basics")) {
                return "Beginner";
            }
            if (containsAny(text, "deep dive", "benchmark", "evaluation", "architecture", "advanced")) {
                return "Advanced";
            }
            return "Intermediate";
        }

        private static String sanitizeSummary(String summary) {
            if (summary == null || summary.isBlank()) {
                return "요약 정보가 없는 아티클입니다.";
            }

            String withoutTags = summary.replaceAll("<[^>]+>", " ");
            return withoutTags.replaceAll("\\s+", " ").trim();
        }

        private static boolean containsAny(String text, String... keywords) {
            for (String keyword : keywords) {
                if (text.contains(keyword)) {
                    return true;
                }
            }
            return false;
        }

        private static String normalize(Article article) {
            return ((article.getTitle() == null ? "" : article.getTitle()) + " "
                    + (article.getSummary() == null ? "" : article.getSummary()))
                    .toLowerCase(Locale.ROOT);
        }
    }
}
