package com.literatureresearch.search.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 按主题检索请求（F1+F2 组合）
 */
@Data
public class SearchByTopicRequest {

    @NotBlank(message = "调研主题不能为空")
    @Size(min = 10, max = 200, message = "主题长度建议 10-200 字")
    private String topic;

    @jakarta.validation.constraints.Min(0)
    private int page = 0;

    @jakarta.validation.constraints.Min(1)
    @jakarta.validation.constraints.Max(100)
    private int size = 20;

    private String sortBy = "RELEVANCE";
    private String sortOrder = "DESC";
}
