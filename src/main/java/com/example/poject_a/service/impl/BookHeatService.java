package com.example.poject_a.service.impl;

import com.example.poject_a.dao.BookHeatRankRepo;
import com.example.poject_a.dao.BookRepo;
import com.example.poject_a.entity.Book;
import com.example.poject_a.entity.BookHeatRank;
import com.example.poject_a.resp.BookHeatRankDTO;
import com.example.poject_a.utils.CopyUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 书籍热度服务类，负责定时更新书籍热度排行榜。
 */
@Service
@Slf4j // 启用 SLF4J 日志
public class BookHeatService {

    @PersistenceContext
    private EntityManager entityManager; // JPA 实体管理器，用于执行原生 SQL 查询


    private static final Logger LOG = LoggerFactory.getLogger(BookHeatService.class);

    @Autowired
    private BookHeatRankRepo rankRepository; // 注入 BookHeatRank 的 Repository

    @Autowired
    private BookRepo bookRepository;

    @Value("${heat.weights.like}")
    private float likeWeight; // 从配置文件读取点赞权重

    @Value("${heat.weights.collect}")
    private float collectWeight; // 从配置文件读取收藏权重

    @Value("${heat.weights.comment}")
    private float commentWeight; // 从配置文件读取评论权重

    @Value("${heat.rank.top-n}")
    private int topN; // 从配置文件读取排行榜最大条目数


    @Transactional(readOnly = true)
    public Page<BookHeatRankDTO> getHeatRankPage(String periodType, String periodValue, int page, int size) {
        // 校验参数
        if (page < 0) {
            throw new IllegalArgumentException("页码不能小于 0");
        }
        if (size <= 0) {
            throw new IllegalArgumentException("每页条数必须大于 0");
        }

        // 转换 periodType 为枚举
        BookHeatRank.PeriodType type;
        try {
            type = BookHeatRank.PeriodType.valueOf(periodType.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("时间段类型无效，必须是 ALL, YEAR 或 MONTH");
        }

        // 分页查询
        Pageable pageable = PageRequest.of(page, size);
        Page<BookHeatRank> rankPage = rankRepository.findByPeriodTypeAndPeriodValueOrderByHeatScoreDesc(
                type, periodValue, pageable);

        // 转换为 DTO
        return rankPage.map(rank -> {
            // 用 CopyUtil 复制基础字段
            BookHeatRankDTO dto = CopyUtil.copy(rank, BookHeatRankDTO.class);
            // 补充书名和作者
            Book book = bookRepository.findById(rank.getBookId())
                    .orElseThrow(() -> new RuntimeException("书籍 ID " + rank.getBookId() + " 不存在"));
            dto.setBookTitle(book.getTitle());
            dto.setAuthor(book.getAuthor());
            return dto;
        });
    }

    /**
     * 定时任务，每小时更新书籍热度排行榜。
     * 使用 cron 表达式从配置文件读取调度时间。
     */
    @Scheduled(cron = "${heat.rank.update-cron}")
    @Transactional // 确保数据库操作在事务中执行
    public void updateHeatRank() {
        LOG.info("Starting heat rank update at {}", LocalDateTime.now()); // 记录任务开始时间

        LocalDateTime now = LocalDateTime.now(); // 获取当前时间

        String currentYear = now.format(DateTimeFormatter.ofPattern("yyyy")); // 当前年份，如 "2025"
        String currentMonth = now.format(DateTimeFormatter.ofPattern("yyyy-MM")); // 当前月份，如 "2025-04"

        // 更新三个时间段的热度数据
        updatePeriod(BookHeatRank.PeriodType.ALL, "ALL"); // 全时间
        updatePeriod(BookHeatRank.PeriodType.YEAR, currentYear); // 本年度
        updatePeriod(BookHeatRank.PeriodType.MONTH, currentMonth); // 本月

        LOG.info("Heat rank update completed at {}", LocalDateTime.now()); // 记录任务完成时间
    }

    /**
     * 更新指定时间段的热度排行数据。
     *
     * @param periodType 时间范围类型（ALL, YEAR, MONTH）
     * @param periodValue 时间范围值（如 "ALL", "2025", "2025-04"）
     */
    private void updatePeriod(BookHeatRank.PeriodType periodType, String periodValue) {
        // 删除该时间段的旧数据
        rankRepository.deleteByPeriod(periodType, periodValue);

        // 计算该时间段的热度统计数据
        Map<Long, BookHeatRank> heatMap = calculateHeatStats(periodType, periodValue);

        // 按热度得分降序排序并取前 topN 名
        List<BookHeatRank> rankedList = heatMap.values().stream()
                .sorted((a, b) -> b.getHeatScore().compareTo(a.getHeatScore()))
                .limit(topN)
                .collect(Collectors.toList());

        // 设置排名位置（从 1 开始）
        for (int i = 0; i < rankedList.size(); i++) {
            rankedList.get(i).setRankPosition(i + 1);
        }

        // 批量保存到数据库
        rankRepository.saveAll(rankedList);
    }

    /**
     * 计算指定时间段的热度统计数据。
     *
     * @param periodType 时间范围类型
     * @param periodValue 时间范围值
     * @return Map<书籍ID, 热度记录>
     */
    private Map<Long, BookHeatRank> calculateHeatStats(BookHeatRank.PeriodType periodType, String periodValue) {
        Map<Long, BookHeatRank> heatMap = new HashMap<>(); // 存储书籍热度数据的 Map

        // 构建查询语句
        String likeQuery = buildCountQuery("book_user_likes", "like_status = TRUE", periodType, periodValue);
        String collectQuery = buildCountQuery("book_user_favorites", "favorite_status = TRUE", periodType, periodValue);
        String commentQuery = buildCountQuery("book_comments", "status = 1", periodType, periodValue);

        // 执行查询并填充 heatMap
        executeQuery(likeQuery, heatMap, "like_count", periodType, periodValue);
        executeQuery(collectQuery, heatMap, "collect_count", periodType, periodValue);
        executeQuery(commentQuery, heatMap, "comment_count", periodType, periodValue);

        // 计算每本书的热度得分
        heatMap.values().forEach(this::calculateHeatScore);

        return heatMap;
    }

    /**
     * 构建统计数量的 SQL 查询语句。
     *
     * @param tableName 表名（如 book_user_likes）
     * @param condition 查询条件（如 like_status = TRUE）
     * @param periodType 时间范围类型
     * @param periodValue 时间范围值
     * @return 完整的 SQL 查询语句
     */
    private String buildCountQuery(String tableName, String condition, BookHeatRank.PeriodType periodType, String periodValue) {
        String timeFilter = ""; // 时间筛选条件
        if (periodType == BookHeatRank.PeriodType.YEAR) {
            timeFilter = " AND YEAR(create_time) = :year"; // 年份筛选
        } else if (periodType == BookHeatRank.PeriodType.MONTH) {
            timeFilter = " AND YEAR(create_time) = :year AND MONTH(create_time) = :month"; // 年月筛选
        }
        // 返回完整的 SQL
        return "SELECT book_id, COUNT(*) as count FROM " + tableName +
                " WHERE " + condition + timeFilter + " GROUP BY book_id";
    }

    /**
     * 执行 SQL 查询并填充热度数据。
     *
     * @param sql SQL 查询语句
     * @param heatMap 热度数据 Map
     * @param field 要填充的字段（如 like_count）
     * @param periodType 时间范围类型（传递给新对象）
     * @param periodValue 时间范围值（传递给新对象）
     */
    private void executeQuery(String sql, Map<Long, BookHeatRank> heatMap, String field,
                              BookHeatRank.PeriodType periodType, String periodValue) {
        Query query = entityManager.createNativeQuery(sql); // 创建原生 SQL 查询

        // 设置时间参数
        if (sql.contains(":year")) {
            query.setParameter("year", Integer.parseInt(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy"))));
        }
        if (sql.contains(":month")) {
            query.setParameter("month", Integer.parseInt(LocalDateTime.now().format(DateTimeFormatter.ofPattern("MM"))));
        }

        // 执行查询并获取结果
        List<Object[]> results = query.getResultList();
        for (Object[] row : results) {
            Long bookId = ((Number) row[0]).longValue(); // 书籍 ID
            Integer count = ((Number) row[1]).intValue(); // 统计数量

            // 如果 Map 中没有该书籍，则创建一个新对象
            BookHeatRank rank = heatMap.computeIfAbsent(bookId, id -> {
                BookHeatRank r = new BookHeatRank();
                r.setBookId(id);
                r.setPeriodType(periodType); // 设置时间范围类型
                r.setPeriodValue(periodValue); // 设置时间范围值
                r.setLastUpdated(LocalDateTime.now()); // 设置更新时间
                return r;
            });

            // 根据字段填充数据
            switch (field) {
                case "like_count":
                    rank.setLikeCount(count);
                    break;
                case "collect_count":
                    rank.setCollectCount(count);
                    break;
                case "comment_count":
                    rank.setCommentCount(count);
                    break;
            }
        }
    }

    /**
     * 计算单本书的热度得分。
     *
     * @param rank 书籍热度对象
     */
    private void calculateHeatScore(BookHeatRank rank) {
        BigDecimal score = BigDecimal.valueOf(rank.getLikeCount() * likeWeight) // 点赞得分
                .add(BigDecimal.valueOf(rank.getCollectCount() * collectWeight)) // 收藏得分
                .add(BigDecimal.valueOf(rank.getCommentCount() * commentWeight)); // 评论得分
        rank.setHeatScore(score); // 设置总热度得分
    }
}