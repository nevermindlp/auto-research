package com.literatureresearch.favorite;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FavoriteRepository extends JpaRepository<Favorite, Long> {

    List<Favorite> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<Favorite> findByUserIdAndCategoryOrderByCreatedAtDesc(Long userId, String category);

    Optional<Favorite> findByUserIdAndPaper_Id(Long userId, String paperId);

    boolean existsByUserIdAndPaper_Id(Long userId, String paperId);
}
