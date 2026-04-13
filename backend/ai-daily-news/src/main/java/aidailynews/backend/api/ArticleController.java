package aidailynews.backend.api;

import aidailynews.backend.article.OfficialArticleService;
import aidailynews.backend.article.LikedArticleService;
import aidailynews.backend.article.OfficialArticleService.OfficialArticle;
import aidailynews.backend.article.LikedArticleService.LikedArticleSnapshot;
import aidailynews.backend.article.LikedArticleService.SaveLikedArticleCommand;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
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
    private final LikedArticleService likedArticleService;

    public ArticleController(
            OfficialArticleService officialArticleService,
            LikedArticleService likedArticleService
    ) {
        this.officialArticleService = officialArticleService;
        this.likedArticleService = likedArticleService;
    }

    @GetMapping
    public List<ArticleCardResponse> listArticles() {
        List<OfficialArticle> articles = officialArticleService.fetchArticles();
        Set<String> likedUrls = likedArticleService.findLikedUrls(
                articles.stream().map(OfficialArticle::url).toList()
        );

        return articles.stream()
                .map(article -> ArticleCardResponse.from(article, likedUrls.contains(article.url())))
                .toList();
    }

    @GetMapping("/liked")
    public List<LikedArticleResponse> listLikedArticles() {
        return likedArticleService.listLikedArticles().stream()
                .map(LikedArticleResponse::from)
                .toList();
    }

    @PostMapping("/liked")
    public LikedArticleResponse saveLikedArticle(@RequestBody SaveLikedArticleRequest request) {
        return LikedArticleResponse.from(likedArticleService.saveLike(request.toCommand()));
    }

    @DeleteMapping("/liked")
    public void removeLikedArticle(@RequestParam String url) {
        likedArticleService.removeLike(url);
    }

    record ArticleCardResponse(
            String provider,
            String contentType,
            String title,
            String source,
            String summary,
            String url,
            OffsetDateTime publishedAt,
            boolean liked
    ) {
        private static ArticleCardResponse from(OfficialArticle article, boolean liked) {
            return new ArticleCardResponse(
                    article.provider(),
                    article.contentType(),
                    article.title(),
                    article.source(),
                    article.summary(),
                    article.url(),
                    article.publishedAt(),
                    liked
            );
        }
    }

    record SaveLikedArticleRequest(
            String provider,
            String contentType,
            String title,
            String source,
            String summary,
            String url,
            OffsetDateTime publishedAt
    ) {
        SaveLikedArticleCommand toCommand() {
            return new SaveLikedArticleCommand(
                    provider,
                    contentType,
                    title,
                    source,
                    summary,
                    url,
                    publishedAt
            );
        }
    }

    record LikedArticleResponse(
            String provider,
            String contentType,
            String title,
            String source,
            String summary,
            String url,
            OffsetDateTime publishedAt,
            OffsetDateTime likedAt
    ) {
        static LikedArticleResponse from(LikedArticleSnapshot article) {
            return new LikedArticleResponse(
                    article.provider(),
                    article.contentType(),
                    article.title(),
                    article.source(),
                    article.summary(),
                    article.url(),
                    article.publishedAt(),
                    article.likedAt()
            );
        }
    }
}
