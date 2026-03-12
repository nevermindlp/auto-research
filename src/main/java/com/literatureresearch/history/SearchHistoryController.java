package com.literatureresearch.history;

import com.literatureresearch.history.dto.SearchHistoryDto;
import com.literatureresearch.user.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * F5 检索历史 API
 */
@RestController
@RequestMapping("/api/history")
public class SearchHistoryController {

    private final SearchHistoryService historyService;
    private final UserService userService;

    public SearchHistoryController(SearchHistoryService historyService, UserService userService) {
        this.historyService = historyService;
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<List<SearchHistoryDto>> listHistory() {
        Long userId = userService.getCurrentUserId();
        List<SearchHistoryDto> list = historyService.listByUser(userId);
        return ResponseEntity.ok(list);
    }
}
