package com.literatureresearch.search.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * F2 文献检索响应（分页）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchResponse {

    private List<PaperDto> papers;
    private int page;
    private int size;
    private long total;
}
