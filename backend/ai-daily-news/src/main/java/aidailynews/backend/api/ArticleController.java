package aidailynews.backend.api;

import aidailynews.backend.article.OfficialArticleService;
import aidailynews.backend.article.OfficialArticleService.OfficialArticle;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@CrossOrigin(origins = {
        "http://localhost:5173",
        "http://127.0.0.1:5173"
})
@RestController
@RequestMapping("/api/articles")
public class ArticleController {

    private final OfficialArticleService officialArticleService;

    public ArticleController(OfficialArticleService officialArticleService) {
        this.officialArticleService = officialArticleService;
    }

    @GetMapping
    public List<ArticleCardResponse> listArticles() {
        return officialArticleService.fetchArticles().stream()
                .map(ArticleCardResponse::from)
                .toList();
    }

    record ArticleCardResponse(
            String provider,
            String contentType,
            String title,
            String source,
            String summary,
            String url,
            OffsetDateTime publishedAt
    ) {
        private static ArticleCardResponse from(OfficialArticle article) {
            return new ArticleCardResponse(
                    article.provider(),
                    article.contentType(),
                    article.title(),
                    article.source(),
                    article.summary(),
                    article.url(),
                    article.publishedAt()
            );
        }
    }
}
