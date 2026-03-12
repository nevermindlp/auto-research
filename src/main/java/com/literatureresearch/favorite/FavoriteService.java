package com.literatureresearch.favorite;

import com.literatureresearch.paper.Paper;
import com.literatureresearch.paper.PaperRepository;
import com.literatureresearch.search.dto.PaperDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * F6 文献收藏服务
 */
@Service
public class FavoriteService {

    private static final Logger logger = LoggerFactory.getLogger(FavoriteService.class);

    private final FavoriteRepository favoriteRepository;
    private final PaperRepository paperRepository;

    public FavoriteService(FavoriteRepository favoriteRepository, PaperRepository paperRepository) {
        this.favoriteRepository = favoriteRepository;
        this.paperRepository = paperRepository;
    }

    @Transactional
    public Favorite addFavorite(Long userId, PaperDto paperDto, String category) {
        if (favoriteRepository.existsByUserIdAndPaper_Id(userId, paperDto.getId())) {
            throw new IllegalArgumentException("该文献已在收藏夹中");
        }

        Paper paper = paperRepository.findById(paperDto.getId())
                .orElseGet(() -> {
                    Paper p = toPaper(paperDto);
                    return paperRepository.save(p);
                });

        Favorite favorite = Favorite.builder()
                .userId(userId)
                .paper(paper)
                .category(category)
                .build();
        return favoriteRepository.save(favorite);
    }

    @Transactional
    public void removeFavorite(Long userId, String paperId) {
        favoriteRepository.findByUserIdAndPaper_Id(userId, paperId)
                .ifPresent(favoriteRepository::delete);
    }

    public List<Favorite> listByUser(Long userId) {
        return favoriteRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public List<Favorite> listByUserAndCategory(Long userId, String category) {
        return favoriteRepository.findByUserIdAndCategoryOrderByCreatedAtDesc(userId, category);
    }

    private Paper toPaper(PaperDto dto) {
        return Paper.builder()
                .id(dto.getId())
                .title(dto.getTitle())
                .authors(dto.getAuthors() != null ? dto.getAuthors() : List.of())
                .summary(dto.getSummary())
                .source(dto.getSource())
                .publishedDate(dto.getPublishedDate())
                .pdfUrl(dto.getPdfUrl())
                .doi(dto.getDoi())
                .citationCount(dto.getCitationCount())
                .build();
    }
}
