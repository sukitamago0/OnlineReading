package com.example.poject_a.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "book_heat_rank")
@Data
public class BookHeatRank {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long rankId;

    @Column(name = "book_id", nullable = false)
    private Long bookId;

    @Enumerated(EnumType.STRING)
    @Column(name = "period_type", nullable = false)
    private PeriodType periodType;

    @Column(name = "period_value", nullable = false)
    private String periodValue;

    @Column(name = "like_count")
    private Integer likeCount = 0;

    @Column(name = "collect_count")
    private Integer collectCount = 0;

    @Column(name = "comment_count")
    private Integer commentCount = 0;

    @Column(name = "heat_score", precision = 15, scale = 2)
    private BigDecimal heatScore = BigDecimal.ZERO;

    @Column(name = "rank_position", nullable = false)
    private Integer rankPosition;

    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;

    public enum PeriodType {
        ALL, YEAR, MONTH
    }
}