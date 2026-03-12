package com.literatureresearch.favorite.dto;

import com.literatureresearch.search.dto.PaperDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * F6 收藏请求
 */
@Data
public class FavoriteRequest {

    @NotNull
    @Valid
    private PaperDto paper;

    private String category;
}
