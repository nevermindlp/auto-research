package com.literatureresearch.favorite;

import com.literatureresearch.favorite.dto.FavoriteRequest;
import com.literatureresearch.search.dto.PaperDto;
import com.literatureresearch.user.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * F6 文献收藏 API
 */
@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    private final FavoriteService favoriteService;
    private final UserService userService;

    public FavoriteController(FavoriteService favoriteService, UserService userService) {
        this.favoriteService = favoriteService;
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> addFavorite(@Valid @RequestBody FavoriteRequest request) {
        Long userId = userService.getCurrentUserId();
        Favorite favorite = favoriteService.addFavorite(userId, request.getPaper(), request.getCategory());
        return ResponseEntity.ok(Map.of(
                "id", favorite.getId(),
                "message", "收藏成功"
        ));
    }

    @DeleteMapping("/{paperId}")
    public ResponseEntity<Map<String, String>> removeFavorite(@PathVariable String paperId) {
        Long userId = userService.getCurrentUserId();
        favoriteService.removeFavorite(userId, paperId);
        return ResponseEntity.ok(Map.of("message", "已取消收藏"));
    }

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> listFavorites(@RequestParam(required = false) String category) {
        Long userId = userService.getCurrentUserId();
        List<Favorite> favorites = category != null && !category.isBlank()
                ? favoriteService.listByUserAndCategory(userId, category)
                : favoriteService.listByUser(userId);

        List<Map<String, Object>> result = favorites.stream()
                .map(f -> Map.<String, Object>of(
                        "id", f.getId(),
                        "paper", toPaperDto(f.getPaper()),
                        "category", f.getCategory() != null ? f.getCategory() : ""
                ))
                .collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    private Map<String, Object> toPaperDto(com.literatureresearch.paper.Paper p) {
        return Map.of(
                "id", p.getId(),
                "title", p.getTitle(),
                "authors", p.getAuthors(),
                "summary", p.getSummary() != null ? p.getSummary() : "",
                "source", p.getSource(),
                "publishedDate", p.getPublishedDate() != null ? p.getPublishedDate().toString() : "",
                "pdfUrl", p.getPdfUrl() != null ? p.getPdfUrl() : ""
        );
    }
}
