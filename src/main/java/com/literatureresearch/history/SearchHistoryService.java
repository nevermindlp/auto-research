package com.literatureresearch.history;

import com.literatureresearch.config.AppProperties;
import com.literatureresearch.history.dto.SearchHistoryDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * F5 检索历史服务
 */
@Service
public class SearchHistoryService {

    private static final Logger logger = LoggerFactory.getLogger(SearchHistoryService.class);

    private final SearchHistoryRepository repository;
    private final AppProperties appProperties;

    public SearchHistoryService(SearchHistoryRepository repository, AppProperties appProperties) {
        this.repository = repository;
        this.appProperties = appProperties;
    }

    @Transactional
    public void save(Long userId, String topic, List<String> keywords) {
        SearchHistory history = SearchHistory.builder()
                .userId(userId)
                .topic(topic)
                .keywords(keywords)
                .build();
        repository.save(history);

        // 保持最近 N 条，删除更早的记录
        List<SearchHistory> all = repository.findByUserIdOrderByCreatedAtDesc(userId);
        int max = appProperties.getHistory().getMaxRecordsPerUser();
        if (all.size() > max) {
            all.subList(max, all.size()).forEach(repository::delete);
        }
    }

    public List<SearchHistoryDto> listByUser(Long userId) {
        return repository.findByUserIdOrderByCreatedAtDesc(
                        userId, PageRequest.of(0, appProperties.getHistory().getMaxRecordsPerUser()))
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    private SearchHistoryDto toDto(SearchHistory h) {
        return SearchHistoryDto.builder()
                .id(h.getId())
                .topic(h.getTopic())
                .keywords(h.getKeywords())
                .createdAt(h.getCreatedAt())
                .build();
    }
}
