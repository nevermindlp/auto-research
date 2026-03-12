package com.literatureresearch.report;

import com.literatureresearch.report.dto.ReportRequest;
import com.literatureresearch.report.dto.ReportResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * F4 调研报告生成 API
 */
@RestController
@RequestMapping("/api/report")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @PostMapping("/generate")
    public ResponseEntity<?> generateReport(@Valid @RequestBody ReportRequest request) {
        ReportResponse response = reportService.generateReport(request);

        if ("WORD".equals(response.getFormat())) {
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + response.getFilename() + "\"")
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .body(response.getFileContent());
        } else {
            return ResponseEntity.ok(response);
        }
    }
}
