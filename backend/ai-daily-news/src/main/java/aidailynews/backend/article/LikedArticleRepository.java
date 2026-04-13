package aidailynews.backend.article;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LikedArticleRepository extends JpaRepository<LikedArticle, Long> {

    List<LikedArticle> findAllByOrderByLikedAtDesc();

    Optional<LikedArticle> findByUrl(String url);

    List<LikedArticle> findByUrlIn(Collection<String> urls);

    void deleteByUrl(String url);
}
