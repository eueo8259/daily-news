package aidailynews.backend.presentation.article;

import aidailynews.backend.application.article.LikedArticleService;
import aidailynews.backend.application.article.OfficialArticleService;
import aidailynews.backend.domain.article.OfficialArticle;
import aidailynews.backend.presentation.article.dto.ArticleCardResponse;
import aidailynews.backend.presentation.article.dto.LikedArticleResponse;
import aidailynews.backend.presentation.article.dto.SaveLikedArticleRequest;
import java.util.List;
import java.util.Set;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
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
}
