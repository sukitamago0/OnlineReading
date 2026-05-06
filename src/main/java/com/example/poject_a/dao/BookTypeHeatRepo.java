package com.example.poject_a.dao;

import com.example.poject_a.entity.BookHeatRank;
import com.example.poject_a.entity.BookTypeHeat;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 种类热度排行数据访问层，操作 book_type_heat 表。
 */
@Repository
public interface BookTypeHeatRepo extends JpaRepository<BookTypeHeat, Long> {

    /**
     * 清空指定时间段的种类热度数据。
     * @param periodType 时间范围类型（枚举：ALL, YEAR, MONTH）
     * @param periodValue 时间范围值（"ALL", "2025", "2025-04"）
     */
    @Modifying
    @Query("DELETE FROM BookTypeHeat r WHERE r.periodType = :periodType AND r.periodValue = :periodValue")
    void deleteByPeriod(BookTypeHeat.PeriodType periodType, String periodValue);

    /**
     * 查询指定时间段的种类热度排行（分页）。
     * @param periodType 时间范围类型
     * @param periodValue 时间范围值
     * @param pageable 分页参数
     * @return 按热度降序的种类热度列表
     */
    List<BookTypeHeat> findByPeriodTypeAndPeriodValueOrderByHeatScoreDesc(
            BookTypeHeat.PeriodType periodType, String periodValue, Pageable pageable);

    /**
     * 统计指定时间段的种类热度总数。
     * @param periodType 时间范围类型
     * @param periodValue 时间范围值
     * @return 总数
     */
    long countByPeriodTypeAndPeriodValue(BookTypeHeat.PeriodType periodType, String periodValue);

    /**
     * 聚合查询：按类型统计书籍热度总和。
     * 修改理由：从 BookHeatRankRepo 搬过来，改为 BookTypeHeatRepo 的职责，逻辑更合理。
     * @param periodType 时间范围类型（字符串，与前端一致）
     * @param periodValue 时间范围值
     * @return List<Object[]>，每项包含 [typeId, heatScore]
     */
    @Query("SELECT b.type.id, SUM(bhr.heatScore) as heatScore " +
            "FROM BookHeatRank bhr JOIN Book b ON bhr.bookId = b.id " +
            "WHERE bhr.periodType = :periodType AND bhr.periodValue = :periodValue " +
            "GROUP BY b.type.id")
    List<Object[]> aggregateHeatByType(BookHeatRank.PeriodType periodType, String periodValue);
}