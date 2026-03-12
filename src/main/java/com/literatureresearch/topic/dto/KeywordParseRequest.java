package com.literatureresearch.topic.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * F1 主题解析请求
 */
@Data
public class KeywordParseRequest {

    @NotBlank(message = "调研主题不能为空")
    @Size(min = 10, max = 200, message = "主题长度建议 10-200 字")
    private String topic;
}
