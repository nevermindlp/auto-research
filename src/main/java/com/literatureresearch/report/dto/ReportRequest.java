package com.literatureresearch.report.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/**
 * F4 调研报告生成请求
 */
@Data
public class ReportRequest {

    @NotEmpty(message = "文献 ID 列表不能为空")
    private List<String> paperIds;

    /** 报告格式: MARKDOWN, WORD */
    private String format = "MARKDOWN";

    private String title;
}
