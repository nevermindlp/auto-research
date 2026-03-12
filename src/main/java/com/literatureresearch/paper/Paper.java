package com.literatureresearch.paper;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * 文献元数据实体（用于收藏等持久化场景）
 */
@Entity
@Table(name = "papers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Paper {

    @Id
    @Column(length = 50)
    private String id;  // arXiv ID 或外部系统 ID

    @Column(nullable = false, length = 500)
    private String title;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "paper_authors", joinColumns = @JoinColumn(name = "paper_id"))
    @Column(name = "author")
    private List<String> authors = new ArrayList<>();

    @Column(columnDefinition = "TEXT")
    private String summary;

    @Column(length = 100)
    private String source;  // arXiv, PubMed, CNKI 等

    private Instant publishedDate;

    @Column(length = 500)
    private String pdfUrl;

    @Column(length = 500)
    private String doi;

    private Integer citationCount;  // 引用数（若数据源提供）
}
