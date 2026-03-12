package com.literatureresearch.search.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.Instant;

/**
 * F2 文献检索请求
 */
@Data
public class SearchRequest {

    @NotNull(message = "关键词列表不能为空")
    private java.util.List<String> keywords;

    @Min(0)
    private int page = 0;

    @Min(1)
    @Max(100)
    private int size = 20;

    /** 时间范围：起始日期 */
    private Instant startDate;

    /** 时间范围：结束日期 */
    private Instant endDate;

    /** 排序方式: RELEVANCE, SUBMITTED_DATE, LAST_UPDATED */
    private String sortBy = "RELEVANCE";

    /** 排序方向: ASC, DESC */
    private String sortOrder = "DESC";
}
