package com.literatureresearch.favorite;

import com.literatureresearch.common.entity.BaseEntity;
import com.literatureresearch.paper.Paper;
import jakarta.persistence.*;
import lombok.*;

/**
 * 文献收藏实体 F6
 */
@Entity
@Table(name = "favorites")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Favorite extends BaseEntity {

    @Column(nullable = false)
    private Long userId;

    @ManyToOne(cascade = CascadeType.PERSIST, fetch = FetchType.EAGER)
    @JoinColumn(name = "paper_id", nullable = false)
    private Paper paper;

    @Column(length = 100)
    private String category;  // 收藏分类
}
