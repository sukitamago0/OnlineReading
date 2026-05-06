package com.example.poject_a.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "book_type_heat")
@Getter
@Setter
public class BookTypeHeat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "type_id", nullable = false)
    private Long typeId;

    @Column(name = "total_view_count", nullable = false)
    private Integer totalViewCount = 0;

    @Column(name = "total_like_count", nullable = false)
    private Integer totalLikeCount = 0;

    @Column(name = "total_collect_count", nullable = false)
    private Integer totalCollectCount = 0;

    @Column(name = "total_comment_count", nullable = false)
    private Integer totalCommentCount = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "period_type", nullable = false)
    private PeriodType periodType;

    @Column(name = "period_value", nullable = false)
    private String periodValue;

    @Column(name = "heat_score", nullable = false)
    private BigDecimal heatScore = BigDecimal.ZERO;

    @Column(name = "rank_position", nullable = false)
    private Integer rankPosition = 0;

    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "type_id", insertable = false, updatable = false)
    private BookType type; // 关联 BookType

    public enum PeriodType {
        ALL, YEAR, MONTH
    }

}