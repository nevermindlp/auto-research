package com.literatureresearch.report;

import com.literatureresearch.paper.Paper;
import com.literatureresearch.paper.PaperRepository;
import com.literatureresearch.report.dto.ReportRequest;
import com.literatureresearch.report.dto.ReportResponse;
import com.literatureresearch.search.ArxivClient;
import com.literatureresearch.search.dto.PaperDto;
import org.apache.poi.xwpf.usermodel.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * F4 调研报告生成服务
 */
@Service
public class ReportService {

    private static final Logger logger = LoggerFactory.getLogger(ReportService.class);
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd")
            .withZone(ZoneId.systemDefault());

    private final ArxivClient arxivClient;
    private final PaperRepository paperRepository;

    public ReportService(ArxivClient arxivClient, PaperRepository paperRepository) {
        this.arxivClient = arxivClient;
        this.paperRepository = paperRepository;
    }

    /**
     * 生成调研报告
     */
    public ReportResponse generateReport(ReportRequest request) {
        List<PaperDto> papers = fetchPapers(request.getPaperIds());

        if (papers.isEmpty()) {
            throw new IllegalArgumentException("未找到有效的文献数据");
        }

        String format = request.getFormat() != null ? request.getFormat().toUpperCase() : "MARKDOWN";
        String title = request.getTitle() != null ? request.getTitle() : "文献调研报告";

        if ("WORD".equals(format)) {
            byte[] content = generateWordReport(title, papers);
            return ReportResponse.builder()
                    .fileContent(content)
                    .filename(title + ".docx")
                    .format("WORD")
                    .build();
        } else {
            String content = generateMarkdownReport(title, papers);
            return ReportResponse.builder()
                    .content(content)
                    .format("MARKDOWN")
                    .build();
        }
    }

    private List<PaperDto> fetchPapers(List<String> paperIds) {
        Map<String, PaperDto> byId = new HashMap<>();
        for (String id : paperIds) {
            paperRepository.findById(id)
                    .map(this::toDto)
                    .ifPresent(dto -> byId.put(id, dto));
        }
        List<String> toFetch = paperIds.stream().filter(id -> !byId.containsKey(id)).toList();
        if (!toFetch.isEmpty()) {
            for (PaperDto p : arxivClient.fetchByIds(toFetch)) {
                if (p.getId() != null) byId.put(p.getId(), p);
            }
        }
        return paperIds.stream()
                .map(byId::get)
                .filter(Objects::nonNull)
                .toList();
    }

    private String generateMarkdownReport(String title, List<PaperDto> papers) {
        StringBuilder sb = new StringBuilder();
        sb.append("# ").append(title).append("\n\n");
        sb.append("生成时间: ").append(DATE_FORMAT.format(Instant.now())).append("\n\n");
        sb.append("---\n\n");

        sb.append("## 1. 研究背景\n\n");
        sb.append("本报告基于 ").append(papers.size()).append(" 篇相关文献的检索结果，对研究主题进行综述。\n\n");

        sb.append("## 2. 主要发现\n\n");
        for (int i = 0; i < papers.size(); i++) {
            PaperDto p = papers.get(i);
            sb.append("### ").append(i + 1).append(". ").append(p.getTitle()).append("\n\n");
            if (p.getSummary() != null) {
                sb.append(p.getSummary()).append("\n\n");
            }
            sb.append("- **作者**: ").append(String.join(", ", p.getAuthors() != null ? p.getAuthors() : List.of())).append("\n");
            sb.append("- **来源**: ").append(p.getSource()).append("\n");
            if (p.getPublishedDate() != null) {
                sb.append("- **发表日期**: ").append(DATE_FORMAT.format(p.getPublishedDate())).append("\n");
            }
            sb.append("\n");
        }

        sb.append("## 3. 关键结论\n\n");
        sb.append("综合上述文献，可归纳出以下关键结论，供后续研究参考。\n\n");

        sb.append("## 4. 参考文献\n\n");
        for (int i = 0; i < papers.size(); i++) {
            PaperDto p = papers.get(i);
            String authors = p.getAuthors() != null ? String.join(", ", p.getAuthors()) : "";
            String year = p.getPublishedDate() != null ? DATE_FORMAT.format(p.getPublishedDate()).substring(0, 4) : "n.d.";
            sb.append("[").append(i + 1).append("] ").append(authors)
                    .append(" (").append(year).append("). ")
                    .append(p.getTitle()).append(". ")
                    .append(p.getSource());
            if (p.getPdfUrl() != null) sb.append(". ").append(p.getPdfUrl());
            sb.append("\n");
        }

        return sb.toString();
    }

    private byte[] generateWordReport(String title, List<PaperDto> papers) {
        try (XWPFDocument doc = new XWPFDocument()) {
            XWPFParagraph titlePara = doc.createParagraph();
            titlePara.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun titleRun = titlePara.createRun();
            titleRun.setBold(true);
            titleRun.setFontSize(18);
            titleRun.setText(title);

            doc.createParagraph().createRun().setText("");

            XWPFParagraph meta = doc.createParagraph();
            meta.createRun().setText("生成时间: " + DATE_FORMAT.format(Instant.now()));

            doc.createParagraph().createRun().setText("");

            XWPFParagraph h1 = doc.createParagraph();
            h1.createRun().setBold(true);
            h1.createRun().setText("1. 研究背景");
            doc.createParagraph().createRun().setText("本报告基于 " + papers.size() + " 篇相关文献的检索结果。");

            doc.createParagraph().createRun().setText("");

            XWPFParagraph h2 = doc.createParagraph();
            h2.createRun().setBold(true);
            h2.createRun().setText("2. 主要发现");

            for (int i = 0; i < papers.size(); i++) {
                PaperDto p = papers.get(i);
                XWPFParagraph pPara = doc.createParagraph();
                pPara.createRun().setBold(true);
                pPara.createRun().setText((i + 1) + ". " + p.getTitle());
                if (p.getSummary() != null) {
                    doc.createParagraph().createRun().setText(p.getSummary());
                }
                doc.createParagraph().createRun().setText("作者: " + String.join(", ", p.getAuthors() != null ? p.getAuthors() : List.of()));
            }

            XWPFParagraph refTitle = doc.createParagraph();
            refTitle.createRun().setBold(true);
            refTitle.createRun().setText("3. 参考文献");

            for (int i = 0; i < papers.size(); i++) {
                PaperDto p = papers.get(i);
                String authors = p.getAuthors() != null ? String.join(", ", p.getAuthors()) : "";
                String year = p.getPublishedDate() != null ? DATE_FORMAT.format(p.getPublishedDate()).substring(0, 4) : "n.d.";
                doc.createParagraph().createRun()
                        .setText("[" + (i + 1) + "] " + authors + " (" + year + "). " + p.getTitle() + ". " + p.getSource());
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            doc.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            logger.error("Failed to generate Word report", e);
            throw new RuntimeException("Word 报告生成失败", e);
        }
    }

    private PaperDto toDto(Paper p) {
        return PaperDto.builder()
                .id(p.getId())
                .title(p.getTitle())
                .authors(p.getAuthors())
                .summary(p.getSummary())
                .source(p.getSource())
                .publishedDate(p.getPublishedDate())
                .pdfUrl(p.getPdfUrl())
                .doi(p.getDoi())
                .citationCount(p.getCitationCount())
                .build();
    }
}
