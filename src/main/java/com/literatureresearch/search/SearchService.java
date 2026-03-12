package com.literatureresearch.search;

import com.literatureresearch.search.dto.PaperDto;
import com.literatureresearch.search.dto.SearchRequest;
import com.literatureresearch.search.dto.SearchResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * F2/F3 文献检索与筛选排序服务
 */
@Service
public class SearchService {

    private static final Logger logger = LoggerFactory.getLogger(SearchService.class);

    private final ArxivClient arxivClient;

    public SearchService(ArxivClient arxivClient) {
        this.arxivClient = arxivClient;
    }

    /**
     * 执行检索，支持分页、筛选、排序
     */
    public SearchResponse search(SearchRequest request) {
        String sortBy = mapSortBy(request.getSortBy());
        String sortOrder = mapSortOrder(request.getSortOrder());

        int start = request.getPage() * request.getSize();
        int maxResults = Math.min(request.getSize() * 2, 100);  // 多取一些以便筛选

        List<PaperDto> papers = arxivClient.search(
                request.getKeywords(),
                start,
                maxResults,
                sortBy,
                sortOrder
        );

        // F3 时间范围筛选
        Stream<PaperDto> stream = papers.stream();
        if (request.getStartDate() != null) {
            Instant startDate = request.getStartDate();
            stream = stream.filter(p -> p.getPublishedDate() != null && !p.getPublishedDate().isBefore(startDate));
        }
        if (request.getEndDate() != null) {
            Instant endDate = request.getEndDate();
            stream = stream.filter(p -> p.getPublishedDate() != null && !p.getPublishedDate().isAfter(endDate));
        }

        List<PaperDto> filtered = stream.collect(Collectors.toList());

        // 内存排序（若 API 已按指定方式排序，此处可简化）
        filtered = sortPapers(filtered, request.getSortBy(), request.getSortOrder());

        // 分页截取
        int from = Math.min(request.getPage() * request.getSize(), filtered.size());
        int to = Math.min(from + request.getSize(), filtered.size());
        List<PaperDto> pageResult = filtered.subList(from, to);

        return SearchResponse.builder()
                .papers(pageResult)
                .page(request.getPage())
                .size(request.getSize())
                .total(filtered.size())
                .build();
    }

    private List<PaperDto> sortPapers(List<PaperDto> papers, String sortBy, String sortOrder) {
        Comparator<PaperDto> comparator = switch (sortBy != null ? sortBy.toUpperCase() : "RELEVANCE") {
            case "SUBMITTED_DATE", "LAST_UPDATED" -> Comparator.comparing(
                    PaperDto::getPublishedDate,
                    Comparator.nullsLast(Comparator.naturalOrder())
            );
            case "CITATION_COUNT" -> Comparator.comparing(
                    PaperDto::getCitationCount,
                    Comparator.nullsLast(Comparator.naturalOrder())
            );
            default -> Comparator.comparing(PaperDto::getTitle, Comparator.nullsLast(String::compareTo));
        };

        if ("DESC".equalsIgnoreCase(sortOrder)) {
            comparator = comparator.reversed();
        }
        return papers.stream().sorted(comparator).collect(Collectors.toList());
    }

    private String mapSortBy(String sortBy) {
        return switch (sortBy != null ? sortBy.toUpperCase() : "RELEVANCE") {
            case "SUBMITTED_DATE" -> "submittedDate";
            case "LAST_UPDATED" -> "lastUpdatedDate";
            default -> "relevance";
        };
    }

    private String mapSortOrder(String sortOrder) {
        return "ASC".equalsIgnoreCase(sortOrder) ? "ascending" : "descending";
    }
}
