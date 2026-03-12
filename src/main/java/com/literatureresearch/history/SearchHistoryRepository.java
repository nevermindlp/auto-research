package com.literatureresearch.history;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SearchHistoryRepository extends JpaRepository<SearchHistory, Long> {

    List<SearchHistory> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    List<SearchHistory> findByUserIdOrderByCreatedAtDesc(Long userId);
}
