package aidailynews.backend.article;

import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ArticleSelectionService {

    public List<Article> selectTopArticles(List<Article> candidates, int limit) {
        return candidates.stream()
                .sorted(Comparator.comparing(Article::getPublishedAt, this::comparePublishedAt).reversed())
                .limit(limit)
                .toList();
    }

    private int comparePublishedAt(OffsetDateTime left, OffsetDateTime right) {
        OffsetDateTime safeLeft = left != null ? left : OffsetDateTime.MIN;
        OffsetDateTime safeRight = right != null ? right : OffsetDateTime.MIN;
        return safeLeft.compareTo(safeRight);
    }
}
