package com.literatureresearch.history;

import com.literatureresearch.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * 检索历史实体 F5
 */
@Entity
@Table(name = "search_history")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SearchHistory extends BaseEntity {

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false, length = 500)
    private String topic;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "search_history_keywords", joinColumns = @JoinColumn(name = "search_history_id"))
    @Column(name = "keyword")
    private List<String> keywords = new ArrayList<>();
}
