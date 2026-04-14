package aidailynews.backend.infrastructure.persistence.likedarticle;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LikedArticleJpaRepository extends JpaRepository<LikedArticleEntity, Long> {

    List<LikedArticleEntity> findAllByOrderByLikedAtDesc();

    Optional<LikedArticleEntity> findByUrl(String url);

    List<LikedArticleEntity> findByUrlIn(Collection<String> urls);

    void deleteByUrl(String url);
}
