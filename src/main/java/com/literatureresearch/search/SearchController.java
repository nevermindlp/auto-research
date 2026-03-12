package com.literatureresearch.search;

import com.literatureresearch.history.SearchHistoryService;
import com.literatureresearch.search.dto.SearchByTopicRequest;
import com.literatureresearch.search.dto.SearchRequest;
import com.literatureresearch.search.dto.SearchResponse;
import com.literatureresearch.topic.TopicParseService;
import com.literatureresearch.user.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * F2/F3 文献检索 API
 */
@RestController
@RequestMapping("/api/search")
public class SearchController {

    private final SearchService searchService;
    private final TopicParseService topicParseService;
    private final SearchHistoryService historyService;
    private final UserService userService;

    public SearchController(SearchService searchService, TopicParseService topicParseService,
                            SearchHistoryService historyService, UserService userService) {
        this.searchService = searchService;
        this.topicParseService = topicParseService;
        this.historyService = historyService;
        this.userService = userService;
    }

    /** 按关键词检索 */
    @PostMapping
    public ResponseEntity<SearchResponse> search(@Valid @RequestBody SearchRequest request) {
        SearchResponse response = searchService.search(request);

        Long userId = userService.getCurrentUserId();
        historyService.save(userId, String.join(", ", request.getKeywords()), request.getKeywords());

        return ResponseEntity.ok(response);
    }

    /** 按主题检索（自动解析关键词后检索，典型流程） */
    @PostMapping("/by-topic")
    public ResponseEntity<SearchResponse> searchByTopic(@Valid @RequestBody SearchByTopicRequest request) {
        var parseResult = topicParseService.parseKeywords(request.getTopic());
        if (parseResult.getKeywords().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        SearchRequest searchRequest = new SearchRequest();
        searchRequest.setKeywords(parseResult.getKeywords());
        searchRequest.setPage(request.getPage());
        searchRequest.setSize(request.getSize());
        searchRequest.setSortBy(request.getSortBy());
        searchRequest.setSortOrder(request.getSortOrder());

        SearchResponse response = searchService.search(searchRequest);

        Long userId = userService.getCurrentUserId();
        historyService.save(userId, request.getTopic(), parseResult.getKeywords());

        return ResponseEntity.ok(response);
    }
}
