package com.example.poject_a.dao;

import com.example.poject_a.entity.BookHeatRank;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookHeatRankRepo extends JpaRepository<BookHeatRank, Long> {
    // 清空指定时间段的数据
    @Modifying
    @Query("DELETE FROM BookHeatRank r WHERE r.periodType = :periodType AND r.periodValue = :periodValue")
    void deleteByPeriod(BookHeatRank.PeriodType periodType, String periodValue);

    // 查询指定时间段的排名
    List<BookHeatRank> findByPeriodTypeAndPeriodValueOrderByHeatScoreDesc(
            BookHeatRank.PeriodType periodType, String periodValue);

    // 分页查询指定时间段的排行榜，按热度降序
    Page<BookHeatRank> findByPeriodTypeAndPeriodValueOrderByHeatScoreDesc(
            BookHeatRank.PeriodType periodType, String periodValue, Pageable pageable);

    @Query("SELECT b.type.id, SUM(bhr.heatScore) as heatScore " +
            "FROM BookHeatRank bhr JOIN Book b ON bhr.bookId = b.id " +
            "WHERE bhr.periodType = :periodType AND bhr.periodValue = :periodValue " +
            "GROUP BY b.type.id")
    List<Object[]> aggregateHeatByType(String periodType, String periodValue);
}
