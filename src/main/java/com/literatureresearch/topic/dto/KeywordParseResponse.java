package com.literatureresearch.topic.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * F1 主题解析响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KeywordParseResponse {

    private String topic;
    private List<String> keywords;
}
