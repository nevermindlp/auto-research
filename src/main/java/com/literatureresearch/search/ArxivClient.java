package com.literatureresearch.search;

import com.literatureresearch.config.AppProperties;
import com.literatureresearch.search.dto.PaperDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * arXiv API 客户端
 */
@Component
public class ArxivClient {

    private static final Logger logger = LoggerFactory.getLogger(ArxivClient.class);

    private final WebClient webClient;
    private final AppProperties appProperties;

    public ArxivClient(WebClient.Builder webClientBuilder, AppProperties appProperties) {
        this.appProperties = appProperties;
        this.webClient = webClientBuilder
                .baseUrl(appProperties.getArxiv().getBaseUrl())
                .build();
    }

    /**
     * 根据 ID 列表获取文献元数据
     */
    public List<PaperDto> fetchByIds(List<String> ids) {
        if (ids == null || ids.isEmpty()) return List.of();
        String idList = String.join(",", ids);
        String uri = "?id_list=" + idList;

        try {
            String xml = webClient.get()
                    .uri(uri)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();
            return parseAtomFeed(xml);
        } catch (Exception e) {
            logger.error("arXiv API fetch by id failed: {}", e.getMessage());
            return List.of();
        }
    }

    /**
     * 检索文献
     *
     * @param keywords   关键词列表
     * @param start      分页起始
     * @param maxResults 最大返回数
     * @param sortBy     relevance, lastUpdatedDate, submittedDate
     * @param sortOrder  ascending, descending
     */
    public List<PaperDto> search(List<String> keywords, int start, int maxResults,
                                 String sortBy, String sortOrder) {
        String query = buildQuery(keywords);
        String uri = String.format("?search_query=%s&start=%d&max_results=%d&sortBy=%s&sortOrder=%s",
                query, start, maxResults, sortBy, sortOrder);

        try {
            String xml = webClient.get()
                    .uri(uri)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            return parseAtomFeed(xml);
        } catch (Exception e) {
            logger.error("arXiv API request failed: {}", e.getMessage());
            throw new SearchException("文献检索失败: " + e.getMessage());
        }
    }

    private String buildQuery(List<String> keywords) {
        if (keywords == null || keywords.isEmpty()) {
            return "all:*";
        }
        return keywords.stream()
                .map(k -> "all:" + k.replace(" ", "+"))
                .collect(Collectors.joining("+AND+"));
    }

    private List<PaperDto> parseAtomFeed(String xml) {
        List<PaperDto> papers = new ArrayList<>();
        if (xml == null || xml.isBlank()) return papers;

        // 简单 XML 解析（避免引入额外依赖，使用正则提取）
        String[] entries = xml.split("<entry>");
        for (int i = 1; i < entries.length; i++) {
            String entry = entries[i];
            try {
                PaperDto dto = parseEntry(entry);
                if (dto != null) papers.add(dto);
            } catch (Exception e) {
                logger.warn("Failed to parse entry: {}", e.getMessage());
            }
        }
        return papers;
    }

    private PaperDto parseEntry(String entry) {
        String id = extractTag(entry, "id");
        if (id == null) return null;
        // id 格式: http://arxiv.org/abs/2401.12345v1
        String arxivId = id.contains("/abs/") ? id.substring(id.lastIndexOf("/abs/") + 5) : id;
        arxivId = arxivId.replaceAll("v\\d+$", "");

        String title = extractTag(entry, "title");
        if (title != null) title = title.replace("\n", " ").trim();

        String summary = extractTag(entry, "summary");
        if (summary != null) summary = summary.replace("\n", " ").trim();

        List<String> authors = new ArrayList<>();
        int authorStart = 0;
        while (true) {
            int idx = entry.indexOf("<name>", authorStart);
            if (idx < 0) break;
            int end = entry.indexOf("</name>", idx);
            if (end < 0) break;
            authors.add(entry.substring(idx + 6, end).trim());
            authorStart = end + 7;
        }

        String published = extractTag(entry, "published");
        Instant publishedDate = null;
        if (published != null) {
            try {
                publishedDate = Instant.parse(published);
            } catch (Exception ignored) {}
        }

        String pdfUrl = "https://arxiv.org/pdf/" + arxivId + ".pdf";

        return PaperDto.builder()
                .id(arxivId)
                .title(title != null ? title : "")
                .authors(authors)
                .summary(summary)
                .source("arXiv")
                .publishedDate(publishedDate)
                .pdfUrl(pdfUrl)
                .build();
    }

    private String extractTag(String xml, String tag) {
        String open = "<" + tag + ">";
        String close = "</" + tag + ">";
        int start = xml.indexOf(open);
        if (start < 0) return null;
        start += open.length();
        int end = xml.indexOf(close, start);
        if (end < 0) return null;
        return xml.substring(start, end).trim();
    }

    public static class SearchException extends RuntimeException {
        public SearchException(String message) {
            super(message);
        }
    }
}
