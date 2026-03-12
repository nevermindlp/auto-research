package com.literatureresearch.search.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

/**
 * 文献 DTO（不暴露实体）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaperDto {

    private String id;
    private String title;
    private List<String> authors;
    private String summary;
    private String source;
    private Instant publishedDate;
    private String pdfUrl;
    private String doi;
    private Integer citationCount;
}
