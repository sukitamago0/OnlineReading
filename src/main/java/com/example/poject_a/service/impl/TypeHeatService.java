package com.example.poject_a.service.impl;

import com.example.poject_a.dao.BookTypeHeatRepo;
import com.example.poject_a.entity.BookHeatRank;
import com.example.poject_a.entity.BookTypeHeat;
import com.example.poject_a.resp.TypeHeatRankDto;
import com.example.poject_a.utils.CopyUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 书籍种类热度服务类，负责更新和查询种类热度排行榜。
 * 通过定时任务每天更新，使用 CopyUtil 转换数据。
 */
@Service
public class TypeHeatService {

    // 日志记录器，静态初始化
    private static final Logger LOG = LoggerFactory.getLogger(TypeHeatService.class);

    @Autowired
    private BookTypeHeatRepo typeHeatRepository;

    /**
     * 更新指定时间范围的种类热度排行。
     * 修改理由：聚合逻辑从 BookHeatRankRepo 移到 BookTypeHeatRepo，职责更清晰。
     * @param periodType 时间范围类型（字符串，如 "ALL"）
     * @param periodValue 时间范围值（如 "ALL", "2025", "2025-04"）
     */
    @Transactional
    public void updateTypeHeatRank(String periodType, String periodValue) {
        try {
            LOG.info("更新类型热度排行: periodType={}, periodValue={}", periodType, periodValue);

            // 转为枚举类型，用于 Repository 的删除和查询
            BookTypeHeat.PeriodType enumPeriodType = BookTypeHeat.PeriodType.valueOf(periodType.toUpperCase());

            // 删除旧数据
            typeHeatRepository.deleteByPeriod(enumPeriodType, periodValue);

            // 聚合类型热度数据，用 typeHeatRepository 而不是 heatRankRepository
            List<Object[]> aggregates = typeHeatRepository.aggregateHeatByType(BookHeatRank.PeriodType.valueOf(periodType), periodValue);

            // 转成 BookTypeHeat 实体列表
            List<BookTypeHeat> ranks = aggregates.stream().map(row -> {
                BookTypeHeat rank = new BookTypeHeat();
                rank.setTypeId((Long) row[0]);
                rank.setPeriodType(enumPeriodType); // 用枚举类型
                rank.setPeriodValue(periodValue);
                rank.setHeatScore((BigDecimal) row[1]);
                return rank;
            }).collect(Collectors.toList());

            // 批量保存
            typeHeatRepository.saveAll(ranks);

            // 更新排名
            updateRankPositions(enumPeriodType, periodValue);
        } catch (Exception e) {
            LOG.error("更新类型热度排行失败: periodType={}, periodValue={}, error={}", periodType, periodValue, e.getMessage(), e);
            throw new RuntimeException("更新种类热度排行失败: " + e.getMessage(), e);
        }
    }

    /**
     * 更新指定时间范围的排名。
     * @param periodType 时间范围类型（枚举）
     * @param periodValue 时间范围值
     */
    private void updateRankPositions(BookTypeHeat.PeriodType periodType, String periodValue) {
        List<BookTypeHeat> ranks = typeHeatRepository.findByPeriodTypeAndPeriodValueOrderByHeatScoreDesc(
                periodType, periodValue, PageRequest.of(0, Integer.MAX_VALUE));
        int position = 1;
        for (BookTypeHeat rank : ranks) {
            rank.setRankPosition(position++);
        }
        typeHeatRepository.saveAll(ranks);
    }

    /**
     * 获取分页后的种类热度排行数据。
     * @param periodType 时间范围类型（字符串）
     * @param periodValue 时间范围值
     * @param page 页码
     * @param size 每页条数
     * @return 分页数据
     */
    public Page<TypeHeatRankDto> getTypeHeatRank(String periodType, String periodValue, int page, int size) {
        try {
            LOG.info("获取种类热度排行: periodType={}, periodValue={}, page={}, size={}", periodType, periodValue, page, size);

            // 转为枚举类型
            BookTypeHeat.PeriodType enumPeriodType = BookTypeHeat.PeriodType.valueOf(periodType.toUpperCase());
            Pageable pageable = PageRequest.of(page, size);

            // 查询分页数据
            List<BookTypeHeat> ranks = typeHeatRepository.findByPeriodTypeAndPeriodValueOrderByHeatScoreDesc(
                    enumPeriodType, periodValue, pageable);
            long total = typeHeatRepository.countByPeriodTypeAndPeriodValue(enumPeriodType, periodValue);

            // 转 DTO
            List<TypeHeatRankDto> dtoList = CopyUtil.copyList(ranks, TypeHeatRankDto.class);
            Map<Long, BookTypeHeat> rankMap = ranks.stream()
                    .collect(Collectors.toMap(BookTypeHeat::getTypeId, r -> r));
            dtoList.forEach(dto -> {
                BookTypeHeat rank = rankMap.get(dto.getTypeId());
                if (rank != null && rank.getType() != null) {
                    dto.setTypeName(rank.getType().getTypeName());
                }
            });

            // 构造 Page 对象
            return new PageImpl<>(dtoList, pageable, total);
        } catch (Exception e) {
            LOG.error("获取种类排行失败: periodType={}, periodValue={}, error={}", periodType, periodValue, e.getMessage(), e);
            throw new RuntimeException("获取种类排行失败: " + e.getMessage(), e);
        }
    }

    /**
     * 定时任务：每天更新所有时间维度的排行榜。
     */
    @Scheduled(cron = "${heat.rank.update-cron}")
    @Transactional
    public void updateTypeHeatRank() {
        LOG.info("Starting TypeHeat rank update at {}", LocalDateTime.now());

        LocalDate now = LocalDate.now();
        String currentYear = now.format(DateTimeFormatter.ofPattern("yyyy"));
        String currentMonth = now.format(DateTimeFormatter.ofPattern("yyyy-MM"));

        updateTypeHeatRank("ALL", "ALL");
        updateTypeHeatRank("YEAR", currentYear);
        updateTypeHeatRank("MONTH", currentMonth);

        LOG.info("TypeHeat rank update completed at {}", LocalDateTime.now());
    }
}