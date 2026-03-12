package com.literatureresearch.report.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * F4 调研报告生成响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportResponse {

    private String content;      // Markdown 内容
    private byte[] fileContent;  // Word 文件字节（format=WORD 时）
    private String filename;
    private String format;
}
